package com.unicare.sahatnaintegration.batch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unicare.sahatnaintegration.entity.Schedule;
import com.unicare.sahatnaintegration.entity.Slot;
import com.unicare.sahatnaintegration.repository.ScheduleRepository;
import com.unicare.sahatnaintegration.repository.SlotRepository;
import com.unicare.sahatnaintegration.service.SahatnaApiService;
import com.unicare.sahatnaintegration.service.UpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class BatchJobConfig {

    private final ScheduleRepository scheduleRepository;
    private final SlotRepository slotRepository;
    private final SahatnaApiService sahatnaApiService;
    private final UpdateService updateService;

    // === Schedule Step ===
    @Bean
    public RepositoryItemReader<Schedule> scheduleReader() {
        RepositoryItemReader<Schedule> reader = new RepositoryItemReader<>();
        reader.setRepository(scheduleRepository);
        reader.setMethodName("findAll");
        reader.setPageSize(100);
        reader.setSort(Collections.singletonMap("id", Sort.Direction.ASC));
        return reader;
    }

    @Bean
    public ItemProcessor<Schedule, Schedule> scheduleProcessor() {
        return schedule -> {
            log.info("Processing Schedule ID: {}", schedule.getId());
            return schedule;
        };
    }

    @Bean
    public ItemWriter<Schedule> scheduleWriter() {
        return schedules -> {
            ObjectMapper mapper = new ObjectMapper();
            for (Schedule schedule : schedules) {
                log.info("Sending Schedule ID {} to API", schedule.getId());
                String responseBody = null;
                RuntimeException exceptionToRethrow = null;
                String jsonPayload;
                try {
                    jsonPayload = schedule.toJson();
                } catch (Exception e) {
                    log.error("Failed to generate JSON for Schedule ID {}", schedule.getId(), e);
                    schedule.setApiRequestId(UUID.randomUUID().toString());
                    schedule.setApiTimestamp(LocalDateTime.now().toString());
                    schedule.setApiStatus("ERROR");
                    schedule.setApiError("JSON generation failed: " + e.getMessage());
                    updateService.updateSchedule(schedule);
                    throw e;
                }
                try {
                    responseBody = sahatnaApiService.sendSchedule(jsonPayload);
                    log.info("✅ API Response: {}", responseBody);
                } catch (RuntimeException e) {
                    String message = e.getMessage();
                    if (message.startsWith("Error from Sahatna API")) {
                        int startIdx = message.indexOf("): ") + 3;
                        responseBody = message.substring(startIdx);
                        String statusPart = message.substring(message.indexOf("(") + 1, message.indexOf("): "));
                        boolean isClientError = statusPart.startsWith("4");
                        log.error("❌ API Error Response: {}", responseBody);
                        if (isClientError) {
                            exceptionToRethrow = null; // don't retry
                        } else {
                            exceptionToRethrow = e;
                        }
                    } else {
                        exceptionToRethrow = e;
                    }
                }

                // Parse response if available
                if (responseBody != null) {
                    try {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> respMap = mapper.readValue(responseBody, Map.class);
                        schedule.setApiRequestId((String) respMap.get("requestId"));
                        schedule.setApiTimestamp((String) respMap.get("timestamp"));
                        schedule.setApiStatus((String) respMap.get("status"));
                        if ("ERROR".equals(schedule.getApiStatus())) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> errorList = (List<Map<String, Object>>) respMap.get("error");
                            schedule.setApiError(mapper.writeValueAsString(errorList));
                        } else {
                            schedule.setApiError(null);
                        }
                        updateService.updateSchedule(schedule); // use REQUIRES_NEW
                        log.info("Updated Schedule ID {} with API response", schedule.getId());
                    } catch (Exception parseEx) {
                        log.error("Failed to parse API response for Schedule ID {}: {}", schedule.getId(), parseEx.getMessage(), parseEx);
                        schedule.setApiStatus("ERROR");
                        schedule.setApiError("Parse failed: " + parseEx.getMessage() + "; Raw response: " + responseBody);
                        updateService.updateSchedule(schedule);
                        throw parseEx;
                    }
                }

                if (exceptionToRethrow != null) {
                    throw exceptionToRethrow;
                }
            }
        };
    }

    @Bean
    public SkipListener<Schedule, Schedule> scheduleSkipListener() {
        return new SkipListener<>() {
            @Override
            public void onSkipInProcess(Schedule item, Throwable t) {
                log.error("❌ Failed Schedule ID {} after retries: {}", item.getId(), t.getMessage(), t);
            }
        };
    }

    @Bean
    public Step scheduleStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("scheduleStep", jobRepository)
                .<Schedule, Schedule>chunk(1, transactionManager)
                .reader(scheduleReader())
                .processor(scheduleProcessor())
                .writer(scheduleWriter())
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(Integer.MAX_VALUE)
                .listener(scheduleSkipListener())
                .build();
    }

    // === Slot Step ===
    @Bean
    public RepositoryItemReader<Slot> slotReader() {
        RepositoryItemReader<Slot> reader = new RepositoryItemReader<>();
        reader.setRepository(slotRepository);
        reader.setMethodName("findAll");
        reader.setPageSize(100);
        reader.setSort(Collections.singletonMap("id", Sort.Direction.ASC));
        return reader;
    }

    @Bean
    public ItemProcessor<Slot, Slot> slotProcessor() {
        return slot -> {
            log.info("Processing Slot ID: {}", slot.getId());
            return slot;
        };
    }

    @Bean
    public ItemWriter<Slot> slotWriter() {
        return slots -> {
            ObjectMapper mapper = new ObjectMapper();
            for (Slot slot : slots) {
                log.info("Sending Slot ID {} to API", slot.getId());
                String responseBody = null;
                RuntimeException exceptionToRethrow = null;
                String jsonPayload;
                try {
                    jsonPayload = slot.toJson();
                } catch (Exception e) {
                    log.error("Failed to generate JSON for Slot ID {}", slot.getId(), e);
                    slot.setApiRequestId(UUID.randomUUID().toString());
                    slot.setApiTimestamp(LocalDateTime.now().toString());
                    slot.setApiStatus("ERROR");
                    slot.setApiError("JSON generation failed: " + e.getMessage());
                    updateService.updateSlot(slot);
                    throw e;
                }
                try {
                    responseBody = sahatnaApiService.createSlot(jsonPayload);
                    log.info("✅ API Response: {}", responseBody);
                } catch (RuntimeException e) {
                    String message = e.getMessage();
                    if (message.startsWith("Error from Sahatna API")) {
                        int startIdx = message.indexOf("): ") + 3;
                        responseBody = message.substring(startIdx);
                        String statusPart = message.substring(message.indexOf("(") + 1, message.indexOf("): "));
                        boolean isClientError = statusPart.startsWith("4");
                        log.error("❌ API Error Response: {}", responseBody);
                        if (isClientError) {
                            exceptionToRethrow = null; // don't retry
                        } else {
                            exceptionToRethrow = e;
                        }
                    } else {
                        exceptionToRethrow = e;
                    }
                }

                // Parse response if available
                if (responseBody != null) {
                    try {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> respMap = mapper.readValue(responseBody, Map.class);
                        slot.setApiRequestId((String) respMap.get("requestId"));
                        slot.setApiTimestamp((String) respMap.get("timestamp"));
                        slot.setApiStatus((String) respMap.get("status"));
                        if ("ERROR".equals(slot.getApiStatus())) {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> errorList = (List<Map<String, Object>>) respMap.get("error");
                            slot.setApiError(mapper.writeValueAsString(errorList));
                        } else {
                            slot.setApiError(null);
                        }
                        updateService.updateSlot(slot); // use REQUIRES_NEW
                        log.info("Updated Slot ID {} with API response", slot.getId());
                    } catch (Exception parseEx) {
                        log.error("Failed to parse API response for Slot ID {}: {}", slot.getId(), parseEx.getMessage(), parseEx);
                        slot.setApiStatus("ERROR");
                        slot.setApiError("Parse failed: " + parseEx.getMessage() + "; Raw response: " + responseBody);
                        updateService.updateSlot(slot);
                        throw parseEx;
                    }
                }

                if (exceptionToRethrow != null) {
                    throw exceptionToRethrow;
                }
            }
        };
    }

    @Bean
    public SkipListener<Slot, Slot> slotSkipListener() {
        return new SkipListener<>() {
            @Override
            public void onSkipInProcess(Slot item, Throwable t) {
                log.error("❌ Failed Slot ID {} after retries: {}", item.getId(), t.getMessage(), t);
            }
        };
    }

    @Bean
    public Step slotStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("slotStep", jobRepository)
                .<Slot, Slot>chunk(100, transactionManager) // Input/Output types
                .reader(slotReader())
                .processor(slotProcessor())
                .writer(slotWriter())
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(Integer.MAX_VALUE)
                .listener(slotSkipListener())
                .build();
    }

    @Bean
    public Job sahatnaJob(JobRepository jobRepository, Step scheduleStep, Step slotStep) {
        return new JobBuilder("sahatnaJob", jobRepository)
                .start(scheduleStep)
                .next(slotStep)
                .build();
    }
}
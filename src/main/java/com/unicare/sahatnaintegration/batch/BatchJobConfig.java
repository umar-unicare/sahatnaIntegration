package com.unicare.sahatnaintegration.batch;

import com.unicare.sahatnaintegration.entity.Schedule;
import com.unicare.sahatnaintegration.entity.Slot;
import com.unicare.sahatnaintegration.repository.ScheduleRepository;
import com.unicare.sahatnaintegration.repository.SlotRepository;
import com.unicare.sahatnaintegration.service.SahatnaApiService;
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

import java.util.Collections;

@Slf4j
@Configuration
@EnableBatchProcessing
@RequiredArgsConstructor
public class BatchJobConfig {

    private final ScheduleRepository scheduleRepository;
    private final SlotRepository slotRepository;
    private final SahatnaApiService sahatnaApiService;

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
            for (Schedule schedule : schedules) {
                log.info("Sending Schedule ID {} to API", schedule.getId());
                String response = sahatnaApiService.sendSchedule(schedule.toJson());
                log.info("✅ API Response: {}", response);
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
            for (Slot slot : slots) {  try {
                String response = sahatnaApiService.createSlot(slot.toJson());
                log.info("✅ API Response: {}", response);
            } catch (Exception e) {
                log.error("Failed API call for slot {}", slot.getId(), e);
                throw e; // let Spring Batch handle retry if needed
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
                .build(); // <-- important: call build() to return Step
    }
    @Bean
    public Job sahatnaJob(JobRepository jobRepository, Step scheduleStep, Step slotStep) {
        return new JobBuilder("sahatnaJob", jobRepository)
                .start(scheduleStep)
                .next(slotStep)
                .build();
    }
}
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

    // === Schedule Components ===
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
    public ItemProcessor<Schedule, Void> scheduleProcessor() {
        return schedule -> {
            log.info("Processing schedule ID: {}", schedule.getId());
            // Force load collections to avoid lazy init
            if (schedule.getServiceType() != null) {
                schedule.getServiceType().size();
            }
            if (schedule.getSpecialty() != null) {
                schedule.getSpecialty().size();
            }
            log.debug("Sending payload to /schedules: {}", schedule.toJson());
            String response = sahatnaApiService.sendSchedule(schedule.toJson());
            log.info("✅ Success for Schedule ID {}: {}", schedule.getId(), response);
            return null;
        };
    }

    @Bean
    public ItemWriter<Void> noOpWriter() {
        return items -> {};  // No-op
    }

    @Bean
    public SkipListener<Schedule, Void> scheduleSkipListener() {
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
                .<Schedule, Void>chunk(1, transactionManager)  // One-at-a-time for API limit
                .reader(scheduleReader())
                .processor(scheduleProcessor())
                .writer(noOpWriter())
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(Integer.MAX_VALUE)
                .listener(scheduleSkipListener())
                .build();
    }

    // === Slot Components ===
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
    public ItemProcessor<Slot, Void> slotProcessor() {
        return slot -> {
            log.info("Processing slot ID: {}", slot.getId());
            // Force load collections
            if (slot.getServiceType() != null) {
                slot.getServiceType().size();
            }
            if (slot.getSpecialty() != null) {
                slot.getSpecialty().size();
            }
            log.debug("Sending payload to /slots: {}", slot.toJson());
            String response = sahatnaApiService.createSlot(slot.toJson());
            log.info("✅ Success for Slot ID {}: {}", slot.getId(), response);
            return null;
        };
    }

    @Bean
    public SkipListener<Slot, Void> slotSkipListener() {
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
                .<Slot, Void>chunk(100, transactionManager)
                .reader(slotReader())
                .processor(slotProcessor())
                .writer(noOpWriter())
                .faultTolerant()
                .retry(Exception.class)
                .retryLimit(3)
                .skip(Exception.class)
                .skipLimit(Integer.MAX_VALUE)
                .listener(slotSkipListener())
                .build();
    }

    // === Job ===
    @Bean
    public Job sahatnaJob(JobRepository jobRepository, Step scheduleStep, Step slotStep) {
        return new JobBuilder("sahatnaJob", jobRepository)
                .start(scheduleStep)
                .next(slotStep)
                .build();
    }
}
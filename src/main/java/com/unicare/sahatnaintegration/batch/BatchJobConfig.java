//package com.unicare.sahatnaintegration.batch;
//
//import com.unicare.sahatnaintegration.entity.Schedule;
//import com.unicare.sahatnaintegration.repository.ScheduleRepository;
//import com.unicare.sahatnaintegration.service.SahatnaApiService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.Step;
//import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
//import org.springframework.batch.core.job.builder.JobBuilder;
//import org.springframework.batch.core.repository.JobRepository;
//import org.springframework.batch.core.step.builder.StepBuilder;
//import org.springframework.batch.item.ItemProcessor;
//import org.springframework.batch.item.data.RepositoryItemReader;
//import org.springframework.batch.item.support.ListItemWriter;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.domain.Sort;
//import org.springframework.transaction.PlatformTransactionManager;
//
//import java.util.Collections;
//
//@Slf4j
//@Configuration
//@EnableBatchProcessing
//@RequiredArgsConstructor
//public class BatchJobConfig {
//
//    private final ScheduleRepository scheduleRepository;
//    private final SahatnaApiService sahatnaApiService;
//
//    // === Reader ===
//    @Bean
//    public RepositoryItemReader<Schedule> scheduleReader() {
//        RepositoryItemReader<Schedule> reader = new RepositoryItemReader<>();
//        reader.setRepository(scheduleRepository);
//        reader.setMethodName("findAll");
//        reader.setPageSize(100); // batch size
//        reader.setSort(Collections.singletonMap("id", Sort.Direction.ASC));
//        return reader;
//    }
//
//    // === Processor ===
//    @Bean
//    public ItemProcessor<Schedule, String> scheduleProcessor() {
//        return schedule -> {
//            try {
//                log.info("Processing schedule ID: {}", schedule.getId());
//                String response = sahatnaApiService.sendSchedule(schedule.toJson());
//                log.info("✅ Success for Schedule ID {}: {}", schedule.getId(), response);
//                return "SUCCESS";
//            } catch (Exception e) {
//                log.error("❌ Failed for Schedule ID {}: {}", schedule.getId(), e.getMessage(), e);
//                return "FAILURE";
//            }
//        };
//    }
//
//    // === Writer ===
//    @Bean
//    public ListItemWriter<String> scheduleWriter() {
//        return new ListItemWriter<>();
//    }
//
//    // === Step ===
//    @Bean
//    public Step scheduleStep(JobRepository jobRepository,
//                             PlatformTransactionManager transactionManager) {
//        return new StepBuilder("scheduleStep", jobRepository)
//                .<Schedule, String>chunk(100, transactionManager) // process 100 at a time
//                .reader(scheduleReader())
//                .processor(scheduleProcessor())
//                .writer(scheduleWriter())
//                .faultTolerant()
//                .retry(Exception.class)   // ✅ specify retryable exception
//                .retryLimit(3)            // ✅ retry failed API calls 3 times
//                .build();
//    }
//
//    // === Job ===
//    @Bean
//    public Job scheduleJob(JobRepository jobRepository, Step scheduleStep) {
//        return new JobBuilder("scheduleJob", jobRepository)
//                .start(scheduleStep)
//                .build();
//    }
//}

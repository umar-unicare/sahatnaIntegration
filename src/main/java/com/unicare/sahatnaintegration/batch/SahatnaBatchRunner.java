package com.unicare.sahatnaintegration.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SahatnaBatchRunner implements CommandLineRunner {

    private final JobLauncher jobLauncher;
    private final Job sahatnaJob;
    private final ApplicationContext context;

    @Override
    public void run(String... args) throws Exception {
        JobExecution execution = jobLauncher.run(
                sahatnaJob,
                new JobParametersBuilder()
                        .addLong("startAt", System.currentTimeMillis())
                        .toJobParameters()
        );
        BatchStatus status = execution.getStatus();
        log.info("Batch job finished with status: {}", status);
        int exitCode = (status == BatchStatus.COMPLETED) ? 0 : 1;
        SpringApplication.exit(context, () -> exitCode);
    }
}
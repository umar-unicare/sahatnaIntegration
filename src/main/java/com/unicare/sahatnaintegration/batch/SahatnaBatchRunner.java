//package com.unicare.sahatnaintegration.batch;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.batch.core.Job;
//import org.springframework.batch.core.JobParametersBuilder;
//import org.springframework.batch.core.launch.JobLauncher;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class SahatnaBatchRunner implements CommandLineRunner {
//
//    private final JobLauncher jobLauncher;
//    private final Job scheduleJob;
//
//    @Override
//    public void run(String... args) throws Exception {
//        jobLauncher.run(
//                scheduleJob,
//                new JobParametersBuilder()
//                        .addLong("startAt", System.currentTimeMillis())
//                        .toJobParameters()
//        );
//    }
//}

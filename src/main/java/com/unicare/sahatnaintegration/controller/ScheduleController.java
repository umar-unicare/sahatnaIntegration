package com.unicare.sahatnaintegration.controller;

import com.unicare.sahatnaintegration.entity.Schedule;
import com.unicare.sahatnaintegration.repository.ScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleRepository scheduleRepository;

    @GetMapping
    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    @PostMapping
    public Schedule createSchedule(@RequestBody Schedule schedule) {
        if (schedule.getId() == null) {
            schedule.setId(UUID.randomUUID());
        }

        return scheduleRepository.save(schedule);
    }
}
package com.unicare.sahatnaintegration.repository;

import com.unicare.sahatnaintegration.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
}

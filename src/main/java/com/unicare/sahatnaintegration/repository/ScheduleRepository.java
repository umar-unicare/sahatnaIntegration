package com.unicare.sahatnaintegration.repository;

import com.unicare.sahatnaintegration.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ScheduleRepository extends JpaRepository<Schedule, UUID> {
}

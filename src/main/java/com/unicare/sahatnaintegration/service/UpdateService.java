package com.unicare.sahatnaintegration.service;

import com.unicare.sahatnaintegration.entity.Schedule;
import com.unicare.sahatnaintegration.entity.Slot;
import com.unicare.sahatnaintegration.repository.ScheduleRepository;
import com.unicare.sahatnaintegration.repository.SlotRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateService {

    @Autowired
    private ScheduleRepository scheduleRepository;

    @Autowired
    private SlotRepository slotRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateSchedule(Schedule schedule) {
        scheduleRepository.save(schedule);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateSlot(Slot slot) {
        slotRepository.save(slot);
    }
}
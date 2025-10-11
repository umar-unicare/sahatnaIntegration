//package com.yourpackage.demo; // adjust to your package
//
//import com.unicare.sahatnaintegration.entity.Schedule;
//import com.unicare.sahatnaintegration.entity.Slot;
//import com.unicare.sahatnaintegration.repository.ScheduleRepository;
//import com.unicare.sahatnaintegration.repository.SlotRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.time.OffsetDateTime;
//import java.util.List;
//import java.util.UUID;
//
//@Component
//@RequiredArgsConstructor
//public class DemoDataLoader implements CommandLineRunner {
//
//    private final SlotRepository slotRepository;
//    private final ScheduleRepository scheduleRepository;
//
//    @Override
//    public void run(String... args) {
//        // Fetch the existing schedule by ID
//        Schedule schedule = scheduleRepository.findById(
//                UUID.fromString("11111111-2223-3333-4444-551555555551")
//        ).orElseThrow(() -> new RuntimeException("Schedule not found!"));
//
//        // Create 10 dummy slots
//        for (int i = 0; i < 10; i++) {
////            Slot slot = Slot.builder()
////                    .id(UUID.randomUUID())
////                    .requestId(UUID.randomUUID())
////                    .serviceType(List.of(1))
////                    .specialty(List.of("General Practitioner"))
////                    .appointmentType(1)
////                    .schedule(schedule) // link with your existing schedule
////                    .status("free")
////                    .startTime(OffsetDateTime.parse("2025-10-24T12:00:00+04:00").plusHours(i))
////                    .endTime(OffsetDateTime.parse("2025-10-24T12:30:00+04:00").plusHours(i))
////                    .comment("Demo slot " + (i + 1))
////                    .build();
////
////            slotRepository.save(slot);
//        }
//    }
//}

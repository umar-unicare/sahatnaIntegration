package com.unicare.sahatnaintegration.controller;

import com.unicare.sahatnaintegration.entity.Slot;
import com.unicare.sahatnaintegration.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotRepository slotRepository;

    @GetMapping
    public List<Slot> getAllSlots() {
        return slotRepository.findAll();
    }

    @PostMapping
    public Slot createSlot(@RequestBody Slot slot) {
        if (slot.getId() == null) {
            slot.setId(UUID.randomUUID());
        }
        return slotRepository.save(slot);
    }
}

package com.unicare.sahatnaintegration.controller;

import com.unicare.sahatnaintegration.service.SahatnaApiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/external")
public class SahatnaController {

    private final SahatnaApiService sahatnaApiService;

    public SahatnaController(SahatnaApiService sahatnaApiService) {
        this.sahatnaApiService = sahatnaApiService;
    }

    @PostMapping("/sendSchedule")
    public String sendSchedule(@RequestBody String json) {
        return sahatnaApiService.sendSchedule(json);
    }

    @PostMapping("/createSlot")
    public String createSlot(@RequestBody String json) {
        return sahatnaApiService.createSlot(json);
    }
}

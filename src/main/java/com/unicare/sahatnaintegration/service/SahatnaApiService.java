package com.unicare.sahatnaintegration.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class SahatnaApiService {

    private final WebClient webClient;

    @Value("${sahatna.base-url}")
    private String baseUrl;

    @Value("${sahatna.facility-id}")
    private String facilityId;

    @Value("${sahatna.api-key}")
    private String apiKey;

    public SahatnaApiService(WebClient webClient) {
        this.webClient = webClient;
    }

    public String sendSchedule(String requestBodyJson) {
        return webClient.post()
                .uri(baseUrl + "/schedules")
                .header("Content-Type", "application/json")
                .header("Facility-id", facilityId)
                .header("x-api-key", apiKey)
                .bodyValue(requestBodyJson)
                .retrieve()
                .bodyToMono(String.class)
                .block();  // synchronous call
    }

    public String createSlot(String requestBodyJson) {
        return webClient.post()
                .uri(baseUrl + "/slots")
                .header("Content-Type", "application/json")
                .header("Facility-id", facilityId)
                .header("x-api-key", apiKey)
                .bodyValue(requestBodyJson)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}

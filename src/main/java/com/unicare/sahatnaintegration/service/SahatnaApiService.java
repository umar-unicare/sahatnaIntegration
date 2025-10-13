package com.unicare.sahatnaintegration.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;

@Slf4j
@Service
public class SahatnaApiService {

    private final WebClient webClient;

    @Value("${sahatna.base-url}")
    private String baseUrl;

    @Value("${sahatna.facility-id}")
    private String facilityId;

    @Value("${sahatna.api-key}")
    private String apiKey;

    public SahatnaApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public String sendSchedule(String requestBodyJson) {
        try {
            log.debug("Sending schedule payload: {}", requestBodyJson);
            return webClient.post()
                    .uri(baseUrl + "/schedules")
                    .header("Content-Type", "application/json")
                    .header("FacilityId", facilityId)
                    .header("x-api-key", apiKey)
                    .bodyValue(requestBodyJson)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new RuntimeException(
                                            "Error from Sahatna API (" + response.statusCode() + "): " + body))
                    )
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException(
                    "Sahatna API call failed with status " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().startsWith("Error from Sahatna API")) {
                throw e; // Rethrow the original exception to preserve the message and body
            } else {
                throw new RuntimeException("Unexpected error while calling Sahatna API", e);
            }
        }
    }

    public String createSlot(String requestBodyJson) {
        try {
            log.debug("Sending slot payload: {}", requestBodyJson);
            return webClient.post()
                    .uri(baseUrl + "/slots")
                    .header("Content-Type", "application/json")
                    .header("FacilityId", facilityId)
                    .header("x-api-key", apiKey)
                    .bodyValue(requestBodyJson)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .map(body -> new RuntimeException(
                                            "Error from Sahatna API (" + response.statusCode() + "): " + body))
                    )
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
        } catch (WebClientResponseException e) {
            throw new RuntimeException(
                    "Sahatna API call failed with status " + e.getStatusCode() + ": " + e.getResponseBodyAsString(), e);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().startsWith("Error from Sahatna API")) {
                throw e; // Rethrow the original exception to preserve the message and body
            } else {
                throw new RuntimeException("Unexpected error while calling Sahatna API", e);
            }
        }
    }
}
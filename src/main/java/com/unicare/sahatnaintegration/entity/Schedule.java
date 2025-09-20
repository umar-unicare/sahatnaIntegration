package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Data
@Entity
public class Schedule {

    @Id
    @GeneratedValue
    private UUID id;

    private String requestId;
    private boolean active;
    private String serviceType;
    private String specialty;
    private String provider;
    private String practitioner;
    private String planningStart;
    private String planningEnd;

    public String toJson() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting Schedule to JSON", e);
        }
    }
}

package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.domain.Persistable;

import java.util.UUID;

@Data
@Entity
@Table(name = "schedules")
public class Schedule implements Persistable<UUID> {  // Implement Persistable for custom isNew logic

    @Id
    private UUID id;  // Remove @GeneratedValue to allow manual assignment only

    private String requestId;
    private boolean active;
    private String serviceType;
    private String specialty;
    private String provider;
    private String practitioner;
    private String planningStart;
    private String planningEnd;

    @Transient  // Not persisted in DB
    private boolean isNew = true;  // Flag to indicate new entity (defaults to true)

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PrePersist  // Called before insert
    @PostLoad   // Called after load from DB
    protected void markNotNew() {
        this.isNew = false;  // Mark as existing after persist or load
    }

    public String toJson() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting Schedule to JSON", e);
        }
    }
}
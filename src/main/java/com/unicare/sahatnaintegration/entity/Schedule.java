package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.domain.Persistable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Data
@Entity
@Table(name = "Tbl_DoctorSchedule", schema = "dbo")
public class Schedule implements Persistable<UUID> {

    @Id
    @Column(name = "ScheduleId")
    private UUID id;

    @Column(name = "DoctorId")
    private Integer doctorId;

    @Column(name = "CenterId")
    private Integer centerId;

    @Column(name = "Active")
    private Boolean active;

    @Column(name = "ServiceType")
    private String serviceType;

    @Column(name = "Speciality")
    private String speciality;

    @Column(name = "Provider")
    private String provider;

    @Column(name = "Practitioner")
    private String practitioner;

    @Column(name = "ScheduleDate")
    private LocalDate scheduleDate;

    @Column(name = "Planning_Start")
    private String scheduleStartTime;

    @Column(name = "Planning_End")
    private String scheduleEndTime;

    @Column(name = "CreatedOn")
    private LocalDateTime createdOn;

    @Column(name = "ApiRequestId")
    private String apiRequestId;

    @Column(name = "ApiTimestamp")
    private String apiTimestamp;

    @Column(name = "ApiStatus")
    private String apiStatus;

    @Column(name = "ApiError")
    private String apiError;

    @Transient
    private boolean isNew = true;

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PrePersist
    @PostLoad
    protected void markNotNew() {
        this.isNew = false;
    }

    // Convert to Sahatna API JSON
    public String toJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> dataItem = new HashMap<>();

            // ✅ Use OffsetDateTime to include timezone correctly
            String newStart = scheduleStartTime != null
                    ? scheduleStartTime.toString()
                    : null;
            String newEnd = scheduleEndTime != null
                    ? scheduleEndTime.toString()
                    : null;

            dataItem.put("id", this.provider + "-" + this.practitioner);
            dataItem.put("active", this.active != null ? this.active : true);
            dataItem.put("serviceType", List.of(this.serviceType != null ? this.serviceType : "1"));
            dataItem.put("specialty", List.of(this.speciality != null ? this.speciality : "General Practitioner"));
            dataItem.put("provider", "MF2132");
            dataItem.put("practitioner", this.practitioner);
            dataItem.put("planningHorizon", Map.of(
                    "start", newStart,
                    "end", newEnd
            ));

            Map<String, Object> root = new HashMap<>();
            root.put("requestId", UUID.randomUUID().toString());
            root.put("data", List.of(dataItem));

            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting Schedule to API JSON", e);
        }
    }

}
package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "slots")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Slot {

    @Id
    private UUID id;

    private UUID requestId;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> serviceType;  // e.g., [1,2]

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> specialty;     // e.g., ["SPC-101"]

    private int appointmentType;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    private String status;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    @Column(length = 500)
    private String comment;

    public String toJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> dataItem = new HashMap<>();
            dataItem.put("id", this.id != null ? this.id.toString() : UUID.randomUUID().toString());
            dataItem.put("serviceType", List.of(1));
            dataItem.put("specialty", List.of("General Practitioner"));
            dataItem.put("appointmentType", this.appointmentType);

            // Use scheduleCode instead of UUID
          //  dataItem.put("schedule", this.schedule != null ? this.schedule.getScheduleCode() : null);
            dataItem.put("schedule","albustan-01");

            dataItem.put("status", this.status);

            // Format OffsetDateTime with zone +04:00
            DateTimeFormatter formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
            dataItem.put("start", this.startTime != null ? this.startTime.format(formatter) : null);
            dataItem.put("end", this.endTime != null ? this.endTime.format(formatter) : null);

            dataItem.put("comment", "Assessments should be performed before requesting appointments in this slot.This request is sent from Java Application");

            Map<String, Object> root = new HashMap<>();
            root.put("requestId", this.requestId != null ? this.requestId.toString() : UUID.randomUUID().toString());
            root.put("data", List.of(dataItem));

            return mapper.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON serialization failed for Slot", e);
        }
    }

}
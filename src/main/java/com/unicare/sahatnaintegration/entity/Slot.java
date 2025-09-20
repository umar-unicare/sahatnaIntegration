package com.unicare.sahatnaintegration.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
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

    @Lob
    private String serviceType;   // JSON string like [1,2]

    @Lob
    private String specialty;     // JSON string like ["SPC-101"]

    private int appointmentType;

    @ManyToOne
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;    // FK to Schedule

    private String status;
    private OffsetDateTime startTime;
    private OffsetDateTime endTime;

    @Column(length = 500)
    private String comment;
}

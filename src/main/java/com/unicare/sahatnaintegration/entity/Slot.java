package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "Tbl_DoctorSlots", schema = "dbo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Slot {

    @Id
    @EqualsAndHashCode.Include
    @Column(name = "SlotId")
    private UUID id;

    @Column(name = "DoctorId")
    private Integer doctorId;

    @Column(name = "DoctorName")
    private String doctorName;

    @Column(name = "CenterId")
    private Integer centerId;

    @Column(name = "Fld_AppDate")
    private LocalDate appointmentDate;

    @Column(name = "ShiftName")
    private String shiftName;

    @Column(name = "SlotNumber")
    private Integer slotNumber;

    @Column(name = "SlotDurationInMinutes")
    private Integer slotDuration;

    @Column(name = "Planning_Start")
    private String slotStartTime;

    @Column(name = "Planning_End")
    private String slotEndTime;

    @Column(name = "CreatedOn")
    private LocalDateTime createdOn;

    @Column(name = "ServiceType")
    private String serviceType;

    @Column(name = "Speciality")
    private String speciality;

    @Column(name = "AppointmentType")
    private String appointmentType;

    @Column(name = "Status")
    private String status;

    @Column(name = "Comment")
    private String comment;

    @Column(name = "Fld_appID")
    private String appId;

    @Column(name = "Tbl_Name")
    private String tableName;

    @Column(name = "ScheduleId")
    private String schedule;

    @Column(name = "ApiRequestId")
    private String apiRequestId;

    @Column(name = "ApiTimestamp")
    private String apiTimestamp;

    @Column(name = "ApiStatus")
    private String apiStatus;

    @Column(name = "ApiError")
    private String apiError;

    public String toJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> dataItem = new HashMap<>();

            // ✅ Convert LocalDateTime to OffsetDateTime (adding timezone offset)
            String newStart = slotStartTime != null
                    ? slotStartTime.toString()
                    : null;
            String newEnd = slotEndTime != null
                    ? slotEndTime.toString()
                    : null;

            dataItem.put("id", this.id != null ? this.id.toString() : UUID.randomUUID().toString());
            dataItem.put("serviceType", List.of("1"));
            dataItem.put("specialty", List.of("General Practitioner"));
            dataItem.put("appointmentType", "1");
            dataItem.put("schedule", this.schedule != null ? this.schedule : null);
            dataItem.put("status", this.status);
            dataItem.put("start", newStart); // ✅ No extra quotes
            dataItem.put("end", newEnd);     // ✅ No extra quotes
            dataItem.put("comment", this.comment != null ? this.comment : "Java App Slot Upload");

            Map<String, Object> root = new HashMap<>();
            root.put("requestId", UUID.randomUUID().toString());
            root.put("data", List.of(dataItem));

            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting Slot to API JSON", e);
        }
    }

}
//package com.unicare.sahatnaintegration.entity;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.persistence.*;
//import lombok.Data;
//import org.springframework.data.domain.Persistable;
//
//import java.util.Collections;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//@Data
//@Entity
//@Table(name = "schedules")
//public class Schedule implements Persistable<UUID> {
//
//    @Id
//    private UUID id;
//
//    private String requestId;
//    private boolean active;
//    private String provider;
//    private String practitioner;
//    private String planningStart;
//    private String planningEnd;
//
//    @ElementCollection(fetch = FetchType.EAGER)
//    private List<Integer> serviceType;  // e.g., [1]
//
//    @ElementCollection(fetch = FetchType.EAGER)
//    private List<String> specialty;     // e.g., ["General Practitioner"]
//
//    @Transient
//    private boolean isNew = true;
//
//    @Override
//    public UUID getId() {
//        return id;
//    }
//
//    @Override
//    public boolean isNew() {
//        return isNew;
//    }
//
//    @PrePersist
//    @PostLoad
//    protected void markNotNew() {
//        this.isNew = false;
//    }
//
//    public String toJson() {
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//
//            Map<String, Object> dataItem = new HashMap<>();
//            dataItem.put("id", "albustan-01");
//            dataItem.put("active", "true");
//            dataItem.put("serviceType", this.serviceType != null ? this.serviceType : Collections.emptyList());
//           // dataItem.put("specialty", this.specialty != null ? this.specialty : Collections.emptyList());
//            dataItem.put("speciality","[1]");
//            dataItem.put("provider", this.provider);
//            dataItem.put("practitioner",this.practitioner);
//            dataItem.put("planningHorizon", Map.of("start", this.planningStart, "end", this.planningEnd));
//
//            Map<String, Object> root = new HashMap<>();
//            root.put("requestId", this.requestId != null ? this.requestId : UUID.randomUUID().toString());
//            root.put("data", List.of(dataItem));  // Single item for API limit
//
//            return mapper.writeValueAsString(root);
//        } catch (JsonProcessingException e) {
//            throw new RuntimeException("Error converting Schedule to API JSON", e);
//        }
//    }
//}
package com.unicare.sahatnaintegration.entity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.domain.Persistable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Entity
@Table(name = "schedules")
public class Schedule implements Persistable<UUID> {

    @Id
    private UUID id;

    private String requestId;
    private boolean active;
    private String provider;
    private String practitioner;
    private String planningStart;
    private String planningEnd;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> serviceType;  // e.g., [1]

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> specialty;     // e.g., ["General Practitioner"]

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

    public String toJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, Object> dataItem = new HashMap<>();
            dataItem.put("id", "albustan-01");  // you can change this dynamically
            dataItem.put("active", this.active); // boolean, not string
            dataItem.put("serviceType", List.of(1));
            dataItem.put("specialty", List.of("General Practitioner"));
            dataItem.put("provider", this.provider);
            dataItem.put("practitioner", this.practitioner);
            dataItem.put("planningHorizon", Map.of(
                    "start", this.planningStart,
                    "end", this.planningEnd
            ));

            Map<String, Object> root = new HashMap<>();
            root.put("requestId",
                    this.requestId != null ? this.requestId : UUID.randomUUID().toString());
            root.put("data", List.of(dataItem));  // Single item for API

            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting Schedule to API JSON", e);
        }
    }
}

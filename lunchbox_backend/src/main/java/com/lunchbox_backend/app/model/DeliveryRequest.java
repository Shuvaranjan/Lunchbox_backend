package com.lunchbox_backend.app.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "delivery_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryRequest {

    @Id
    private String id;

    private String userEmail;
    private String phoneNumber;
    private String message;

    private String status; // যেমন: PENDING, APPROVED, DENIED

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
package com.lunchbox_backend.app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "paymentTracking")
public class PaymentTracking {

    @Id
    private String id;

    private String orderId;

    private String userId;

    private double amount;

    // Payment Method: "UPI", "CARD", "COD"
    private String paymentMethod;

    private String transactionId;

    // Status: "INITIATED", "SUCCESS", "FAILED", "REFUNDED"
    @Builder.Default
    private String status = "INITIATED";

    @CreatedDate
    private LocalDateTime paymentDate;
}
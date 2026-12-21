package com.lunchbox_backend.app.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {

    @Id
    private String id;

    private String userId;

    private List<OrderItem> items;

    private Double totalAmount;

    private String deliveryAddress;

    // Status: "PENDING", "CONFIRMED", "PREPARING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED", "RETURN_REQUESTED", "RETURNED"
    @Builder.Default
    private String orderStatus = "PENDING";

    // Payment Status: "UNPAID", "PAID", "FAILED", "REFUNDED"
    @Builder.Default
    private String paymentStatus = "UNPAID";

    // Return Order Fields
    @Builder.Default
    private Boolean returnRequested = false;

    private String returnReason;

    private LocalDateTime returnDate;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItem {
        private String lunchId;
        private String title;
        private Integer quantity;
        private Double price;
    }
}
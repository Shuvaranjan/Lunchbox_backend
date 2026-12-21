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
@Document(collection = "lunches")
public class Lunch {

    @Id
    private String id;

    private String title;

    private String description;

    private double price;

    // Category: jemon "VEG_THALI", "COMBO", "SPECIAL"
    private String category;

    private List<String> items;

    private String imageUrl;

    @Builder.Default
    private boolean available = true;

    private String kitchenId;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
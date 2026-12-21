package com.lunchbox_backend.app.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "payment_methods")
public class PaymentMethod {

    @Id
    private String id;
    private String userId;
    private String type; // UPI, CARD, COD
    private String provider; // GPay, PhonePe, Visa, Mastercard
    private String identifier; // upi@okaxis or last 4 digits (**** 1234)
    private boolean isDefault;

    public PaymentMethod() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
}
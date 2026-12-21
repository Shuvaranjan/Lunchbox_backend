package com.lunchbox_backend.app.dto;

import com.lunchbox_backend.app.model.Address;
import java.util.List;

public class OrderRequest {
    private String userId;
    private List<Object> items;
    private Address address;
    private String paymentMethodId;
    private String paymentType;
    private Integer totalAmount; // int-এর বদলে Integer ব্যবহার করা হয়েছে যাতে null এরর না আসে

    public OrderRequest() {}

    public OrderRequest(String userId, List<Object> items, Address address, String paymentMethodId, String paymentType, Integer totalAmount) {
        this.userId = userId;
        this.items = items;
        this.address = address;
        this.paymentMethodId = paymentMethodId;
        this.paymentType = paymentType;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<Object> getItems() { return items; }
    public void setItems(List<Object> items) { this.items = items; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public String getPaymentMethodId() { return paymentMethodId; }
    public void setPaymentMethodId(String paymentMethodId) { this.paymentMethodId = paymentMethodId; }

    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }

    public Integer getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Integer totalAmount) { this.totalAmount = totalAmount; }
}
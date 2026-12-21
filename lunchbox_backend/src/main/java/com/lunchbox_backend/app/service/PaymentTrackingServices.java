package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.PaymentTracking;
import java.util.List;

public interface PaymentTrackingServices {
    PaymentTracking initiatePayment(PaymentTracking paymentTracking);
    PaymentTracking getPaymentById(String id);
    PaymentTracking getPaymentByOrderId(String orderId);
    List<PaymentTracking> getPaymentsByUserId(String userId);
    PaymentTracking updatePaymentStatus(String id, String status, String transactionId);
}
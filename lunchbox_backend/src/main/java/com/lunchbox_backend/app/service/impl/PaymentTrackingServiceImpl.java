package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.exception.ResourceNotFoundException;
import com.lunchbox_backend.app.model.PaymentTracking;
import com.lunchbox_backend.app.repository.OrderRepository;
import com.lunchbox_backend.app.repository.PaymentTrackingRepository;
import com.lunchbox_backend.app.service.PaymentTrackingServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentTrackingServiceImpl implements PaymentTrackingServices {

    private final PaymentTrackingRepository paymentTrackingRepository;
    private final OrderRepository orderRepository;

    @Override
    public PaymentTracking initiatePayment(PaymentTracking paymentTracking) {
        orderRepository.findById(paymentTracking.getOrderId()).ifPresent(order -> {
            order.setPaymentStatus("PENDING"); // বা তোমার দরকারমতো স্ট্যাটাস
            orderRepository.save(order);
        });
        return paymentTrackingRepository.save(paymentTracking);
    }

    @Override
    public PaymentTracking getPaymentById(String id) {
        return paymentTrackingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found with id: " + id));
    }

    @Override
    public PaymentTracking getPaymentByOrderId(String orderId) {
        return paymentTrackingRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment record not found for orderId: " + orderId));
    }

    @Override
    public List<PaymentTracking> getPaymentsByUserId(String userId) {
        return paymentTrackingRepository.findByUserId(userId);
    }

    @Override
    public PaymentTracking updatePaymentStatus(String id, String status, String transactionId) {
        PaymentTracking payment = getPaymentById(id);
        payment.setStatus(status);
        if (transactionId != null && !transactionId.isBlank()) {
            payment.setTransactionId(transactionId);
        }

        if ("SUCCESS".equalsIgnoreCase(status)) {
            orderRepository.findById(payment.getOrderId()).ifPresent(order -> {
                order.setPaymentStatus("PAID");
                orderRepository.save(order);
            });
        }

        return paymentTrackingRepository.save(payment);
    }
}
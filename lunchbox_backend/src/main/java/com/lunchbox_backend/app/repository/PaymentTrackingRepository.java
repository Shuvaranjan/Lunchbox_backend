package com.lunchbox_backend.app.repository;

import com.lunchbox_backend.app.model.PaymentTracking;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentTrackingRepository extends MongoRepository<PaymentTracking, String> {
    Optional<PaymentTracking> findByOrderId(String orderId);
    List<PaymentTracking> findByUserId(String userId);
}
package com.lunchbox_backend.app.repository;

import com.lunchbox_backend.app.model.DeliveryRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeliveryRequestRepository extends MongoRepository<DeliveryRequest, String> {
}
package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.DeliveryRequest;
import java.util.Optional;

public interface DeliveryRequestService {
    DeliveryRequest saveRequest(DeliveryRequest request);
    Optional<DeliveryRequest> getRequestById(String id);
    DeliveryRequest approveRequest(String id);
    DeliveryRequest denyRequest(String id);

    // নতুন দুটি মেথড
    DeliveryRequest requestReturn(String id);
    DeliveryRequest approveReturn(String id);
}
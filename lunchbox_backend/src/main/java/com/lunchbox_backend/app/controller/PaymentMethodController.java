package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.dto.ApiResponse;
import com.lunchbox_backend.app.model.PaymentMethod;
import com.lunchbox_backend.app.service.PaymentMethodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    @Autowired
    private PaymentMethodService paymentMethodService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentMethod>>> getAllPaymentMethods() {
        return ResponseEntity.ok(ApiResponse.success("Payment methods retrieved", paymentMethodService.getAllPaymentMethods()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentMethod>> addPaymentMethod(@RequestBody PaymentMethod paymentMethod) {
        PaymentMethod savedMethod = paymentMethodService.addPaymentMethod(paymentMethod);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment method added", savedMethod));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deletePaymentMethod(@PathVariable String id) {
        paymentMethodService.deletePaymentMethod(id);
        return ResponseEntity.ok(ApiResponse.success("Payment method removed", "ID: " + id));
    }
}
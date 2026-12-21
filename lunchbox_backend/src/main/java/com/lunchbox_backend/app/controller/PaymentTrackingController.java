package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.dto.ApiResponse;
import com.lunchbox_backend.app.model.PaymentTracking;
import com.lunchbox_backend.app.service.OrderServices;
import com.lunchbox_backend.app.service.PaymentTrackingServices;
import com.lunchbox_backend.app.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentTrackingController {

    private final PaymentTrackingServices paymentTrackingServices;
    private final RazorpayService razorpayService;
    private final OrderServices orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentTracking>> initiatePayment(@RequestBody PaymentTracking paymentTracking) {
        PaymentTracking initiated = paymentTrackingServices.initiatePayment(paymentTracking);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated", initiated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentTracking>> getPaymentById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Payment fetched", paymentTrackingServices.getPaymentById(id)));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentTracking>> getPaymentByOrderId(@PathVariable String orderId) {
        return ResponseEntity.ok(ApiResponse.success("Order payment fetched", paymentTrackingServices.getPaymentByOrderId(orderId)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<PaymentTracking>>> getPaymentsByUserId(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success("User payments fetched", paymentTrackingServices.getPaymentsByUserId(userId)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<PaymentTracking>> updatePaymentStatus(
            @PathVariable String id,
            @RequestParam String status,
            @RequestParam(required = false) String transactionId) {
        return ResponseEntity.ok(ApiResponse.success("Payment status updated",
                paymentTrackingServices.updatePaymentStatus(id, status, transactionId)));
    }

    // 1. Create Razorpay Order
    @PostMapping("/create-razorpay-order")
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> data) {
        try {
            String orderId = data.get("orderId").toString();
            double amount = orderService.getOrderById(orderId).getTotalAmount(); // DB theke exact amount

            String razorpayOrderJson = razorpayService.createRazorpayOrder(amount, orderId);
            return ResponseEntity.ok()
                    .header("Content-Type", "application/json")
                    .body(razorpayOrderJson);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage())); // ba Map.of(...)
        }
    }
    // 2. Verify Payment
    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPayment(@RequestBody Map<String, String> data) {
        String razorpayOrderId = data.get("razorpayOrderId");
        String razorpayPaymentId = data.get("razorpayPaymentId");
        String razorpaySignature = data.get("razorpaySignature");
        String orderId = data.get("orderId");

        boolean isValid = razorpayService.verifyPaymentSignature(razorpayOrderId, razorpayPaymentId, razorpaySignature);

        if (isValid) {
            PaymentTracking paymentTracking = new PaymentTracking();
            paymentTracking.setTransactionId(razorpayPaymentId);
            paymentTracking.setOrderId(orderId != null ? orderId : razorpayOrderId);
            paymentTracking.setStatus("SUCCESS");

            if (orderId != null && !orderId.isEmpty()) {
                var order = orderService.getOrderById(orderId);
                paymentTracking.setUserId(order.getUserId());
                paymentTracking.setAmount(order.getTotalAmount());
                orderService.updateOrderStatus(orderId, "CONFIRMED");
            }

            PaymentTracking saved = paymentTrackingServices.initiatePayment(paymentTracking);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment verified, saved and order confirmed!",
                    "data", saved
            ));
        } else {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid payment signature!"));
        }
    }
}
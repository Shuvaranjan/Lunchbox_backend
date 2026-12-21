package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.dto.ApiResponse;
import com.lunchbox_backend.app.model.Order;
import com.lunchbox_backend.app.service.EmailService;
import com.lunchbox_backend.app.service.OrderServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173", methods = {
        RequestMethod.GET,
        RequestMethod.POST,
        RequestMethod.PUT,
        RequestMethod.PATCH,
        RequestMethod.DELETE,
        RequestMethod.OPTIONS
})
@RequiredArgsConstructor
public class OrderController {

    private final OrderServices orderServices;
    private final EmailService emailService;

    @PostMapping
    public ResponseEntity<ApiResponse<Order>> placeOrder(@RequestBody Order order) {
        Order placed = orderServices.placeOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Order placed successfully", placed));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Order>> getOrderById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Order fetched", orderServices.getOrderById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Order>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.success("All orders fetched", orderServices.getAllOrders()));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Order>>> getOrdersByUser(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success("User orders fetched", orderServices.getOrdersByUserId(userId)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Order>> updateOrderStatus(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            @RequestBody(required = false) Map<String, String> body) {

        String finalStatus = (status != null && !status.isBlank())
                ? status
                : (body != null ? body.get("status") : null);

        if (finalStatus == null || finalStatus.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(ApiResponse.success("Order status updated", orderServices.updateOrderStatus(id, finalStatus)));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<ApiResponse<Order>> requestReturnOrder(
            @PathVariable String id,
            @RequestBody Map<String, String> requestBody) {

        String reason = requestBody.get("returnReason");
        String userEmail = requestBody.get("userEmail");
        Order returnedOrder = orderServices.requestReturnOrder(id, reason);

        String toEmail = "shuvaranjans@gmail.com";
        String subject = "Return Request Received - Order #" + id;
        String body = "Hello Admin,\n\nA return request has been submitted by: " + (userEmail != null ? userEmail : "User") +
                "\n\nOrder ID: " + id +
                "\nReason: " + (reason != null ? reason : "No reason provided");

        emailService.sendApprovalEmail(toEmail, subject, body, userEmail);

        return ResponseEntity.ok(ApiResponse.success("Return request submitted successfully", returnedOrder));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(@PathVariable String id) {
        orderServices.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Order deleted", null));
    }
}
package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.model.DeliveryRequest;
import com.lunchbox_backend.app.service.DeliveryRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*") // প্রয়োজন অনুযায়ী ডোমেইন সেট করবেন
public class DeliveryRequestController {

    @Autowired
    private DeliveryRequestService service;

    @PostMapping
    public ResponseEntity<DeliveryRequest> createRequest(@RequestBody DeliveryRequest request) {
        return ResponseEntity.ok(service.saveRequest(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryRequest> getRequest(@PathVariable String id) {
        return service.getRequestById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<DeliveryRequest> approveRequest(@PathVariable String id) {
        return ResponseEntity.ok(service.approveRequest(id));
    }

    @PutMapping("/{id}/deny")
    public ResponseEntity<DeliveryRequest> denyRequest(@PathVariable String id) {
        return ResponseEntity.ok(service.denyRequest(id));
    }

    // ১. ১০ সেকেন্ডের মধ্যে রিটার্ন রিকোয়েস্ট পাঠানোর এন্ডপয়েন্ট (ফ্রন্টএন্ড থেকে কল হবে)
    @PutMapping("/{id}/return")
    public ResponseEntity<?> requestReturn(@PathVariable String id) {
        try {
            DeliveryRequest updated = service.requestReturn(id);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ২. ইমেইলের লিংকে ক্লিক করলে এটি কল হবে (তাই GetMapping দেওয়া হয়েছে)
    @GetMapping("/{id}/return/approve")
    public ResponseEntity<String> approveReturn(@PathVariable String id) {
        try {
            service.approveReturn(id);
            return ResponseEntity.ok("রিটার্ন সফলভাবে অ্যাপ্রুভ করা হয়েছে! আপনি এখন ওয়েবসাইটে ফিরে যেতে পারেন।");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("এরর: " + e.getMessage());
        }
    }
}
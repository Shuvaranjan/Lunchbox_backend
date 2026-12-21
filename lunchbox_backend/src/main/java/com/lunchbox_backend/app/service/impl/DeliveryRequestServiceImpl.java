package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.model.DeliveryRequest;
import com.lunchbox_backend.app.repository.DeliveryRequestRepository;
import com.lunchbox_backend.app.service.DeliveryRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class DeliveryRequestServiceImpl implements DeliveryRequestService {

    @Autowired
    private DeliveryRequestRepository repository;

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Override
    public DeliveryRequest saveRequest(DeliveryRequest request) {
        request.setStatus("PENDING");
        request.setCreatedAt(LocalDateTime.now());
        return repository.save(request);
    }

    @Override
    public Optional<DeliveryRequest> getRequestById(String id) {
        return repository.findById(id);
    }

    @Override
    public DeliveryRequest approveRequest(String id) {
        DeliveryRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus("APPROVED");
        request.setUpdatedAt(LocalDateTime.now());
        return repository.save(request);
    }

    @Override
    public DeliveryRequest denyRequest(String id) {
        DeliveryRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        request.setStatus("DENIED");
        request.setUpdatedAt(LocalDateTime.now());
        return repository.save(request);
    }

    @Override
    public DeliveryRequest requestReturn(String id) {
        DeliveryRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!"APPROVED".equals(request.getStatus())) {
            throw new RuntimeException("শুধুমাত্র APPROVED অর্ডারই রিটার্ন করা যাবে।");
        }

        long secondsPassed = Duration.between(request.getUpdatedAt(), LocalDateTime.now()).getSeconds();
        if (secondsPassed > 10) {
            throw new RuntimeException("রিটার্ন করার ১০ সেকেন্ডের সময়সীমা শেষ হয়ে গেছে।");
        }

        request.setStatus("RETURN_REQUESTED");
        request.setUpdatedAt(LocalDateTime.now());
        DeliveryRequest savedRequest = repository.save(request);

        sendReturnApprovalEmail(savedRequest);

        return savedRequest;
    }

    @Override
    public DeliveryRequest approveReturn(String id) {
        DeliveryRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!"RETURN_REQUESTED".equals(request.getStatus())) {
            throw new RuntimeException("কোনো পেন্ডিং রিটার্ন রিকোয়েস্ট পাওয়া যায়নি।");
        }

        request.setStatus("RETURNED");
        request.setUpdatedAt(LocalDateTime.now());
        return repository.save(request);
    }

    private void sendReturnApprovalEmail(DeliveryRequest request) {
        String approveLink = "http://localhost:8080/api/requests/" + request.getId() + "/return/approve";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(adminEmail);
        message.setSubject("নতুন রিটার্ন রিকোয়েস্ট - Order ID: " + request.getId());
        message.setText("একটি অর্ডারের জন্য রিটার্ন রিকোয়েস্ট এসেছে।\n\n"
                + "কাস্টমার ইমেইল: " + request.getUserEmail() + "\n"
                + "ফোন নম্বর: " + request.getPhoneNumber() + "\n\n"
                + "রিটার্ন অ্যাপ্রুভ করতে নিচের লিংকে ক্লিক করুন:\n"
                + approveLink);

        mailSender.send(message);
    }
}
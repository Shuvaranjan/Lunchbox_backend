package com.lunchbox_backend.app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender javaMailSender;

    // আগের ৩ প্যারামিটারের মেথড (অন্য কোথাও ব্যবহার করা থাকলে এরর আসবে না)
    public void sendApprovalEmail(String to, String subject, String text) {
        sendApprovalEmail(to, subject, text, null);
    }

    // নতুন ৪ প্যারামিটারের মেথড (replyTo সহ)
    public void sendApprovalEmail(String to, String subject, String text, String replyTo) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        if (replyTo != null && !replyTo.isBlank()) {
            message.setReplyTo(replyTo);
        }

        javaMailSender.send(message);
    }
}
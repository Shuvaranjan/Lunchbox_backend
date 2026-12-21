package com.lunchbox_backend.app.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // ১. Razorpay Order তৈরি করা (টাকা পয়সায় পাঠাতে হয়: 240 INR = 24000 paise)
    public String createRazorpayOrder(double amountInRupees, String receiptId) throws Exception {
        RazorpayClient client = new RazorpayClient(keyId, keySecret);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", (int) Math.round(amountInRupees * 100));
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", receiptId);

        JSONObject notes = new JSONObject();
        notes.put("notes_key", receiptId);
        orderRequest.put("notes", notes);


        Order order = client.orders.create(orderRequest);
        return order.toString();
    }

    // ২. পেমেন্ট সফল হওয়ার পর Signature Verify করা
    public boolean verifyPaymentSignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", razorpayOrderId);
            options.put("razorpay_payment_id", razorpayPaymentId);
            options.put("razorpay_signature", razorpaySignature);

            return Utils.verifyPaymentSignature(options, keySecret);
        } catch (Exception e) {
            return false;
        }
    }
}
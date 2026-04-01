//package com.getonclouds.backend.service;
//
//import com.getonclouds.backend.dto.PaymentRequest;
//import com.razorpay.*;
//import lombok.RequiredArgsConstructor;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//
//@Service
//@RequiredArgsConstructor
//public class PaymentService {
//
//    @Value("${razorpay.key}")
//    private String razorpayKey;
//
//    @Value("${razorpay.secret}")
//    private String razorpaySecret;
//
//    public Order createOrder(PaymentRequest request) throws RazorpayException {
//
//        RazorpayClient razorpayClient =
//                new RazorpayClient(razorpayKey, razorpaySecret);
//
//        JSONObject orderRequest = new JSONObject();
//
//        orderRequest.put("amount", request.getAmount() * 100); // paise
//        orderRequest.put("currency", "INR");
//        orderRequest.put("payment_capture", 1);
//
//        return razorpayClient.orders.create(orderRequest);
//    }
//}
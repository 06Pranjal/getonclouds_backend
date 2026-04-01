//package com.getonclouds.backend.controller;
//
//import com.getonclouds.backend.dto.PaymentRequest;
//import com.getonclouds.backend.service.PaymentService;
//import com.razorpay.Order;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/payments")
//@RequiredArgsConstructor
//public class PaymentController {
//
//    private final PaymentService paymentService;
//
//    @PostMapping("/create-order")
//    public ResponseEntity<?> createOrder(@RequestBody PaymentRequest request) throws Exception {
//
//        Order order = paymentService.createOrder(request);
//
//        return ResponseEntity.ok(order.toString());
//    }
//}
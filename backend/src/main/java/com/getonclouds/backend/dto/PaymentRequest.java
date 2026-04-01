package com.getonclouds.backend.dto;

import lombok.Data;

@Data
public class PaymentRequest {

    private Double amount;
    private String planName;

}
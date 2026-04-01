package com.getonclouds.backend.entity;

import jakarta.persistence.*;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String paymentId;
    private Double amount;
    private String status;

    @ManyToOne
    private User user;
}

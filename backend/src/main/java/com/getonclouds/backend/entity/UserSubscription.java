package com.getonclouds.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class UserSubscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status; // ACTIVE / EXPIRED

    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @ManyToOne
    private User user;

    @ManyToOne
    private SubscriptionPlan plan;
}

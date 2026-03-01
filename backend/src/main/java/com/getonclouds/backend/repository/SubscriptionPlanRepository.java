package com.getonclouds.backend.repository;

import com.getonclouds.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionPlanRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
package com.company.workshop.challenge04.repository;

import com.company.workshop.challenge04.model.PaymentEntity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    Optional<PaymentEntity> findByExternalId(String id);
}

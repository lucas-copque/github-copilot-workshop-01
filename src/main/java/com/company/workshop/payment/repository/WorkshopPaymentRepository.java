package com.company.workshop.payment.repository;

import com.company.workshop.payment.model.WorkshopPayment;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkshopPaymentRepository extends JpaRepository<WorkshopPayment, Long> {

    @Query("select p from WorkshopPayment p where p.id = :id")
    Optional<WorkshopPayment> fetchPaymentAgain(@Param("id") Long id);
}

package com.company.workshop.challenge03.repository;

import com.company.workshop.challenge03.model.VehicleEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<VehicleEntity, Long> {
}

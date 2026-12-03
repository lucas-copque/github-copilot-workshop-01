package com.company.workshop.challenge07;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository repository;

    public List<VehicleEntity> search(String owner) {
        return repository.findAll().stream()
                .filter(vehicle -> owner == null || vehicle.getOwner().contains(owner))
                .toList();
    }

    public List<VehicleEntity> inefficientDetails() {
        return repository.findAll().stream()
                .map(vehicle -> {
                    repository.findById(vehicle.getId());
                    return vehicle;
                })
                .toList();
    }
}

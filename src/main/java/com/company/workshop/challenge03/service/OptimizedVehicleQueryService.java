package com.company.workshop.challenge03.service;

import com.company.workshop.challenge03.model.VehicleEntity;
import com.company.workshop.challenge03.repository.VehicleRepository;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * v2 — implementação corrigida com apoio de IA: {@code details()} usa apenas
 * a consulta já feita por {@code findAll()}, sem nenhuma consulta extra por
 * veículo.
 *
 * <p>Esta é a única implementação registrada como bean Spring
 * ({@code @Service}) neste módulo.</p>
 */
@Service
@RequiredArgsConstructor
public class OptimizedVehicleQueryService implements VehicleQueryService {

    private final VehicleRepository repository;

    @Override
    public List<VehicleEntity> search(String owner) {
        return repository.findAll().stream()
                .filter(vehicle -> owner == null || vehicle.getOwner().contains(owner))
                .toList();
    }

    @Override
    public List<VehicleEntity> details() {
        // Correção: os dados já vêm completos em findAll(); a consulta extra
        // por findById() do código original não agregava nenhuma informação
        // nova e só multiplicava o custo de acesso ao banco.
        return repository.findAll();
    }
}

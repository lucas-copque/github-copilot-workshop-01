package com.company.workshop.challenge03.service;

import com.company.workshop.challenge03.model.VehicleEntity;
import com.company.workshop.challenge03.repository.VehicleRepository;

import java.util.List;

/**
 * v1 — implementação original (sem apoio de IA): {@code details()} executa
 * uma consulta {@code findById} extra e redundante para cada veículo
 * retornado por {@code findAll()} (problema N+1).
 *
 * <p>Não é um bean Spring: fica fora do contexto da aplicação de propósito,
 * para que o app real só possa usar a versão corrigida
 * ({@link OptimizedVehicleQueryService}). Existe para leitura e para o teste
 * {@code VehicleQueryServiceV1Test}, que comprova o N+1.</p>
 */
public class NPlusOneVehicleQueryService implements VehicleQueryService {

    private final VehicleRepository repository;

    public NPlusOneVehicleQueryService(VehicleRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<VehicleEntity> search(String owner) {
        return repository.findAll().stream()
                .filter(vehicle -> owner == null || vehicle.getOwner().contains(owner))
                .toList();
    }

    @Override
    public List<VehicleEntity> details() {
        return repository.findAll().stream()
                .map(vehicle -> {
                    // Bug N+1: consulta extra que não agrega nenhuma informação
                    // nova, pois os dados já vêm completos em findAll().
                    repository.findById(vehicle.getId());
                    return vehicle;
                })
                .toList();
    }
}

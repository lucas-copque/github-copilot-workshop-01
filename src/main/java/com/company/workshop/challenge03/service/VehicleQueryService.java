package com.company.workshop.challenge03.service;

import com.company.workshop.challenge03.model.VehicleEntity;

import java.util.List;

/**
 * Contrato do desafio 03. Duas implementações convivem no mesmo pacote para
 * comparar o "antes" (sem IA) e o "depois" (com IA):
 *
 * <ul>
 *   <li>{@link NPlusOneVehicleQueryService} — v1, com consulta N+1 em
 *   {@code details()}, não é um bean Spring;</li>
 *   <li>{@link OptimizedVehicleQueryService} — v2, bean real usado pela
 *   aplicação, sem consultas redundantes.</li>
 * </ul>
 */
public interface VehicleQueryService {

    List<VehicleEntity> search(String owner);

    List<VehicleEntity> details();
}

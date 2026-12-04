package com.company.workshop.challenge03;

import com.company.workshop.challenge03.model.VehicleEntity;
import com.company.workshop.challenge03.repository.VehicleRepository;
import com.company.workshop.challenge03.service.OptimizedVehicleQueryService;
import com.company.workshop.challenge03.service.VehicleQueryService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma intenção de {@code VehicleQueryServiceV1Test}, agora contra
 * {@link OptimizedVehicleQueryService} (bean real usado pela aplicação):
 * apenas uma chamada a {@code findAll()}, sem nenhuma consulta extra por
 * veículo.
 */
@DisplayName("Challenge03 v2 (com IA) — consulta única elimina o problema N+1")
class VehicleQueryServiceV2Test {

    @Test
    @DisplayName("Indicador positivo: details() usa apenas findAll(), sem nenhuma consulta extra por veículo")
    void detailsExecutesNoExtraQueryPerVehicle() {
        // Arrange
        VehicleRepository repository = mock(VehicleRepository.class);
        List<VehicleEntity> vehicles = List.of(
                VehicleEntity.builder().id(1L).plate("ABC1234").model("Onix").owner("Ana").build(),
                VehicleEntity.builder().id(2L).plate("XYZ5678").model("HB20").owner("Bruno").build(),
                VehicleEntity.builder().id(3L).plate("JKL9999").model("Argo").owner("Carla").build());
        when(repository.findAll()).thenReturn(vehicles);
        VehicleQueryService service = new OptimizedVehicleQueryService(repository);

        // Act
        List<VehicleEntity> result = service.details();

        // Assert
        // Indicador positivo: nenhuma consulta extra por veículo.
        verify(repository, times(1)).findAll();
        verify(repository, never()).findById(anyLong());
        assertEquals(3, result.size());
    }
}

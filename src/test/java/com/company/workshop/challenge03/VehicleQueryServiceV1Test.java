package com.company.workshop.challenge03;

import com.company.workshop.challenge03.model.VehicleEntity;
import com.company.workshop.challenge03.repository.VehicleRepository;
import com.company.workshop.challenge03.service.NPlusOneVehicleQueryService;
import com.company.workshop.challenge03.service.VehicleQueryService;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — evidencia o problema N+1 da implementação original
 * ({@link NPlusOneVehicleQueryService}, sem apoio de IA): para cada veículo
 * retornado por {@code findAll()}, o método faz uma consulta extra e
 * redundante via {@code findById}, multiplicando o número de idas ao banco
 * pelo tamanho da lista.
 */
@DisplayName("Challenge03 v1 (sem IA) — consulta N+1 multiplica idas ao banco por veículo")
class VehicleQueryServiceV1Test {

    @Test
    @DisplayName("Indicador ruim: details() executa uma consulta extra findById() por veículo retornado")
    void detailsExecutesOneExtraQueryPerVehicle() {
        // Arrange
        VehicleRepository repository = mock(VehicleRepository.class);
        List<VehicleEntity> vehicles = List.of(
                VehicleEntity.builder().id(1L).plate("ABC1234").model("Onix").owner("Ana").build(),
                VehicleEntity.builder().id(2L).plate("XYZ5678").model("HB20").owner("Bruno").build(),
                VehicleEntity.builder().id(3L).plate("JKL9999").model("Argo").owner("Carla").build());
        when(repository.findAll()).thenReturn(vehicles);
        when(repository.findById(anyLong())).thenReturn(Optional.empty());
        VehicleQueryService service = new NPlusOneVehicleQueryService(repository);

        // Act
        service.details();

        // Assert
        // Indicador ruim (N+1): uma chamada a findAll() mais uma chamada
        // extra a findById() para cada um dos N veículos — aqui, 3 chamadas
        // redundantes.
        verify(repository, times(vehicles.size())).findById(anyLong());
    }
}

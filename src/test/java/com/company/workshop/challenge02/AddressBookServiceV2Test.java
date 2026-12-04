package com.company.workshop.challenge02;

import com.company.workshop.challenge02.model.Address;
import com.company.workshop.challenge02.service.AddressBookOperations;
import com.company.workshop.challenge02.service.SafeAddressBookService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma intenção de {@code AddressBookServiceV1Test}, agora contra
 * {@link SafeAddressBookService} ({@code removeIf} e exceção de domínio no
 * lugar de NPE), que é o bean real usado pela aplicação.
 */
@DisplayName("Challenge02 v2 (com IA) — tratamento seguro de ausência e remoção concorrente")
class AddressBookServiceV2Test {

    @Test
    @DisplayName("Indicador positivo: normalize() lança exceção de domínio (não NPE) para cliente desconhecido")
    void normalizeThrowsDomainExceptionForUnknownCustomer() {
        // Arrange
        AddressBookOperations service = new SafeAddressBookService();

        // Act & Assert
        // Indicador positivo: erro de domínio explícito em vez de NPE.
        assertThrows(NoSuchElementException.class, () -> service.normalize("desconhecido"));
    }

    @Test
    @DisplayName("Indicador positivo: removeCity() remove todas as ocorrências sem lançar exceção")
    void removeCityRemovesAllOccurrencesWithoutThrowing() {
        // Arrange
        AddressBookOperations service = new SafeAddressBookService();
        service.add("ana", new Address("Rua A", "São Paulo", "00000-000"));
        service.add("ana", new Address("Rua B", "São Paulo", "11111-111"));
        service.add("ana", new Address("Rua C", "Rio de Janeiro", "22222-222"));

        // Act
        service.removeCity("São Paulo");

        // Assert
        assertEquals(0, service.findByCity("ana", "São Paulo").size());
        assertEquals(1, service.findByCity("ana", "Rio de Janeiro").size());
    }
}

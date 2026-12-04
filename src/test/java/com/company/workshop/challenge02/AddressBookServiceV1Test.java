package com.company.workshop.challenge02;

import com.company.workshop.challenge02.model.Address;
import com.company.workshop.challenge02.service.AddressBookOperations;
import com.company.workshop.challenge02.service.UnsafeAddressBookService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ConcurrentModificationException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — reproduz os dois bugs da implementação original
 * ({@link UnsafeAddressBookService}, sem apoio de IA): NPE em
 * {@code normalize} e {@link ConcurrentModificationException} em
 * {@code removeCity}.
 */
@DisplayName("Challenge02 v1 (sem IA) — agenda de endereços quebra com NPE e ConcurrentModificationException")
class AddressBookServiceV1Test {

    @Test
    @DisplayName("Indicador ruim: normalize() lança NullPointerException para cliente desconhecido")
    void normalizeThrowsNullPointerExceptionForUnknownCustomer() {
        // Arrange
        AddressBookOperations service = new UnsafeAddressBookService();

        // Act & Assert
        // Indicador ruim: addresses.get("desconhecido") retorna null, e
        // .get(0) em seguida lança NullPointerException em vez de um erro
        // de domínio claro.
        assertThrows(NullPointerException.class, () -> service.normalize("desconhecido"));
    }

    @Test
    @DisplayName("Indicador ruim: removeCity() lança ConcurrentModificationException com duas ocorrências na mesma cidade")
    void removeCityThrowsConcurrentModificationExceptionWithDuplicateCity() {
        // Arrange
        AddressBookOperations service = new UnsafeAddressBookService();
        service.add("ana", new Address("Rua A", "São Paulo", "00000-000"));
        service.add("ana", new Address("Rua B", "São Paulo", "11111-111"));
        service.add("ana", new Address("Rua C", "Rio de Janeiro", "22222-222"));

        // Act & Assert
        // Indicador ruim: list.remove(address) é chamado dentro do for-each
        // que itera sobre a própria "list", invalidando o iterador assim que
        // há mais de uma remoção na mesma lista.
        assertThrows(ConcurrentModificationException.class, () -> service.removeCity("São Paulo"));
    }

    @Test
    @DisplayName("findByCity() continua funcionando corretamente apesar dos outros bugs")
    void findByCityWorksCorrectlyDespiteOtherBugs() {
        // Arrange
        AddressBookOperations service = new UnsafeAddressBookService();
        service.add("ana", new Address("Rua A", "São Paulo", "00000-000"));

        // Act
        int result = service.findByCity("ana", "São Paulo").size();

        // Assert
        assertEquals(1, result);
    }
}

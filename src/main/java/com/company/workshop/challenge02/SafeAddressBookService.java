package com.company.workshop.challenge02;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;

/**
 * v2 — implementação corrigida com apoio de IA:
 * <ul>
 *   <li>{@code normalize} lança um erro de domínio claro
 *   ({@link NoSuchElementException}) em vez de {@code NullPointerException}
 *   para um cliente desconhecido ou sem endereços;</li>
 *   <li>{@code removeCity} remove todas as ocorrências sem lançar
 *   {@code ConcurrentModificationException}, usando {@code List#removeIf}.</li>
 * </ul>
 *
 * <p>Esta é a única implementação registrada como bean Spring
 * ({@code @Service}), portanto é a que a aplicação real usa através de
 * {@link AddressController}.</p>
 */
@Service
public class SafeAddressBookService implements AddressBookOperations {

    private final Map<String, List<Address>> addresses = new HashMap<>();

    @Override
    public void add(String customer, Address address) {
        addresses.computeIfAbsent(customer, key -> new ArrayList<>()).add(address);
    }

    @Override
    public List<Address> findByCity(String customer, String city) {
        return addresses.getOrDefault(customer, List.of()).stream()
                .filter(address -> address.city().equalsIgnoreCase(city))
                .toList();
    }

    @Override
    public void removeCity(String city) {
        for (List<Address> list : addresses.values()) {
            list.removeIf(address -> address.city().equalsIgnoreCase(city));
        }
    }

    @Override
    public String normalize(String customer) {
        List<Address> customerAddresses = addresses.getOrDefault(customer, List.of());
        Address first = Optional.ofNullable(customerAddresses.isEmpty() ? null : customerAddresses.get(0))
                .orElseThrow(() -> new NoSuchElementException(
                        "Nenhum endereço cadastrado para o cliente: " + customer));
        return first.street().trim().toUpperCase();
    }
}

package com.company.workshop.challenge02.service;

import com.company.workshop.challenge02.model.Address;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * v1 — implementação original (sem apoio de IA): NPE oculto em
 * {@code normalize} e possível {@code ConcurrentModificationException} em
 * {@code removeCity}.
 *
 * <p>Não é um bean Spring: fica fora do contexto da aplicação de propósito,
 * para que o app real só possa usar a versão corrigida
 * ({@link SafeAddressBookService}). Existe para leitura e para o teste
 * {@code AddressBookServiceV1Test}, que comprova os dois bugs.</p>
 */
public class UnsafeAddressBookService implements AddressBookOperations {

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
            for (Address address : list) {
                if (address.city().equalsIgnoreCase(city)) {
                    list.remove(address);
                }
            }
        }
    }

    @Override
    public String normalize(String customer) {
        return addresses.get(customer).get(0).street().trim().toUpperCase();
    }
}

package com.company.workshop.challenge02.service;

import com.company.workshop.challenge02.model.Address;

import java.util.List;

/**
 * Contrato do desafio 02. Duas implementações convivem no mesmo pacote para
 * comparar o "antes" (sem IA) e o "depois" (com IA):
 *
 * <ul>
 *   <li>{@link UnsafeAddressBookService} — v1, com NPE e
 *   {@code ConcurrentModificationException}, não é um bean Spring;</li>
 *   <li>{@link SafeAddressBookService} — v2, bean real usado pela aplicação,
 *   corrigido.</li>
 * </ul>
 */
public interface AddressBookOperations {

    void add(String customer, Address address);

    List<Address> findByCity(String customer, String city);

    void removeCity(String city);

    String normalize(String customer);
}

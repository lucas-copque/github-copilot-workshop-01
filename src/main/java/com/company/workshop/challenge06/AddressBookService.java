package com.company.workshop.challenge06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

/**
 * Bug hunting: NPE oculto em normalize e possível ConcurrentModificationException em removeCity.
 */
@Service
public class AddressBookService {

    private final Map<String, List<Address>> addresses = new HashMap<>();

    public void add(String customer, Address address) {
        addresses.computeIfAbsent(customer, key -> new ArrayList<>()).add(address);
    }

    public List<Address> findByCity(String customer, String city) {
        return addresses.getOrDefault(customer, List.of()).stream()
                .filter(address -> address.city().equalsIgnoreCase(city))
                .toList();
    }

    public void removeCity(String city) {
        for (List<Address> list : addresses.values()) {
            for (Address address : list) {
                if (address.city().equalsIgnoreCase(city)) {
                    list.remove(address);
                }
            }
        }
    }

    public String normalize(String customer) {
        return addresses.get(customer).get(0).street().trim().toUpperCase();
    }
}

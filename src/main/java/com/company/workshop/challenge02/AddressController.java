package com.company.workshop.challenge02;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressBookOperations service;

    @GetMapping("/{customer}")
    public List<Address> byCity(@PathVariable String customer, @RequestParam String city) {
        return service.findByCity(customer, city);
    }

    @PostMapping("/{customer}")
    public void add(@PathVariable String customer, @RequestBody Address address) {
        service.add(customer, address);
    }
}

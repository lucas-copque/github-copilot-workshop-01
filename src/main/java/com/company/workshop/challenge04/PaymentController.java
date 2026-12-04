package com.company.workshop.challenge04;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentProcessingService service;

    @PostMapping
    public PaymentEntity pay(@RequestParam String externalId, @RequestParam double amount) {
        return service.pay(externalId, amount);
    }
}

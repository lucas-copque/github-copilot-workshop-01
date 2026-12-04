package com.company.workshop.challenge03;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleQueryService service;

    @GetMapping
    public List<VehicleEntity> search(@RequestParam(required = false) String owner) {
        return service.search(owner);
    }
}

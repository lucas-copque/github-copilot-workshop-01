package com.company.workshop.finalwarroom;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/war-room")
@RequiredArgsConstructor
public class WarRoomController {

    private final BlackFridayWarRoomService service;

    @GetMapping("/status")
    @Operation(summary = "Snapshot atual do incidente")
    public IncidentSnapshot status() {
        return service.status();
    }

    @PostMapping("/simulate-load")
    @Operation(summary = "Gera carga simulada e atualiza o incidente")
    public IncidentSnapshot simulateLoad(@RequestParam(defaultValue = "10") int requests) {
        return service.simulateLoad(requests);
    }

    @PostMapping("/mitigate")
    @Operation(summary = "Aplica a mitigação do incidente")
    public IncidentSnapshot mitigate() {
        return service.mitigate();
    }

    @PostMapping("/reset")
    @Operation(summary = "Reinicia o cenário de incidente")
    public IncidentSnapshot reset() {
        return service.reset();
    }

    @GetMapping("/timeline")
    @Operation(summary = "Linha do tempo de eventos do incidente")
    public List<IncidentEvent> timeline() {
        return service.timeline();
    }
}

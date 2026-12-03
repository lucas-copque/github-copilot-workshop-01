package com.company.workshop.finalwarroom;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/war-room")
@RequiredArgsConstructor
public class WarRoomController {

    private final BlackFridayWarRoomService service;

    @GetMapping("/status")
    public String status() {
        return service.status();
    }
}

package com.company.workshop.challenge01;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final AuthenticationService service;

    @PostMapping("/login")
    public UserEntity login(@RequestParam String username, @RequestParam String password) {
        return service.authenticate(username, password);
    }
}

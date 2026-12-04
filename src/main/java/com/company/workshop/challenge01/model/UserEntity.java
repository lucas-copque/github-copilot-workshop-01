package com.company.workshop.challenge01.model;

import com.company.workshop.challenge01.service.HashedAuthenticationService;
import com.company.workshop.challenge01.service.PasswordHasher;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    // v1 guarda a senha em texto puro neste campo; v2 guarda o hash
    // (ver HashedAuthenticationService/PasswordHasher).
    private String password;

    // Usado somente pela v2: salt único por usuário para o hash de senha.
    private String salt;

    private String role;

    public UserEntity(Long id, String username, String password, String role) {
        this(id, username, password, null, role);
    }
}

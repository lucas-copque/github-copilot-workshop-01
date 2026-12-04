package com.company.workshop.challenge01.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/**
 * Hash de senha com salt por usuário, usado pela v2 ({@link HashedAuthenticationService}).
 *
 * <p>Implementado com {@link MessageDigest} (SHA-256) para não adicionar uma
 * nova dependência ao projeto. Em uma aplicação real, prefira um algoritmo
 * desenhado para senhas (BCrypt, Argon2 ou PBKDF2 com custo configurável),
 * que são deliberadamente lentos para dificultar ataques de força bruta.</p>
 */
public final class PasswordHasher {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    public static String generateSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hash(String rawPassword, String salt) {
        Objects.requireNonNull(rawPassword, "rawPassword não pode ser nulo");
        Objects.requireNonNull(salt, "salt não pode ser nulo");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.getDecoder().decode(salt));
            byte[] hashed = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo de hash indisponível", e);
        }
    }

    public static boolean matches(String rawPassword, String salt, String expectedHash) {
        return hash(rawPassword, salt).equals(expectedHash);
    }
}

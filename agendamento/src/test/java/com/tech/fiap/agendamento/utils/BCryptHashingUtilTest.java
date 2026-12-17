package com.tech.fiap.agendamento.utils;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BCryptHashingUtilTest {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void hashPasswordDeveGerarHashQueValidaASenhaOriginal() {
        String senha = "senha-segura-123";

        String hash = BCryptHashingUtil.hashPassword(senha);

        assertNotEquals(senha, hash);
        assertTrue(passwordEncoder.matches(senha, hash));
        assertFalse(passwordEncoder.matches("senha-incorreta", hash));
    }

    @Test
    void hashPasswordDeveGerarHashesDiferentesPorUsarSalt() {
        String primeiroHash = BCryptHashingUtil.hashPassword("senha-segura-123");
        String segundoHash = BCryptHashingUtil.hashPassword("senha-segura-123");

        assertNotEquals(primeiroHash, segundoHash);
        assertTrue(passwordEncoder.matches("senha-segura-123", primeiroHash));
        assertTrue(passwordEncoder.matches("senha-segura-123", segundoHash));
    }
}



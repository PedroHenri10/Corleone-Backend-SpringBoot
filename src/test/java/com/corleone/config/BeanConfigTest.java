package com.corleone.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeanConfigTest {

    private final PasswordEncoder passwordEncoder = new BeanConfig().passwordEncoder();

    @Test
    void criaEncoderBcryptQueCodificaESimulaSenha() {
        String senha = "senha-de-teste";
        String hash = passwordEncoder.encode(senha);

        assertTrue(passwordEncoder.matches(senha, hash));
        assertNotEquals(senha, hash);
        assertTrue(hash.startsWith("$2"));
    }
}

package com.tech.fiap.agendamento.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityConfigTest {

    private SecurityConfig config;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        config = new SecurityConfig();
        ReflectionTestUtils.setField(config, "key", keyPair.getPublic());
        ReflectionTestUtils.setField(config, "priv", keyPair.getPrivate());
    }

    @Test
    void jwtEncoderDeveAssinarTokenQuePodeSerDecodificado() {
        JwtEncoder encoder = config.jwtEncoder();
        JwtDecoder decoder = config.jwtDecoder();
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("usuario-123")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(300))
                .claim("perfil", "MEDICO")
                .build();

        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();
        Jwt jwt = decoder.decode(token);

        assertEquals("usuario-123", jwt.getSubject());
        assertEquals("MEDICO", jwt.getClaimAsString("perfil"));
        assertNotNull(jwt.getIssuedAt());
        assertEquals(agora.getEpochSecond(), jwt.getIssuedAt().getEpochSecond());
    }

    @Test
    void jwtDecoderDeveRejeitarTokenAssinadoComOutraChave() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair outraChave = keyPairGenerator.generateKeyPair();
        SecurityConfig outraConfig = new SecurityConfig();
        ReflectionTestUtils.setField(outraConfig, "key", outraChave.getPublic());
        ReflectionTestUtils.setField(outraConfig, "priv", outraChave.getPrivate());

        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("usuario-123")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(300))
                .build();
        String token = outraConfig.jwtEncoder().encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(), claims)).getTokenValue();

        assertThrows(JwtException.class, () -> config.jwtDecoder().decode(token));
    }

    @Test
    void passwordEncoderDeveUsarBcryptEValidarSenha() {
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String senha = "senha-segura-123";
        String hash = passwordEncoder.encode(senha);

        assertNotEquals(senha, hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(passwordEncoder.matches(senha, hash));
        assertFalse(passwordEncoder.matches("senha-incorreta", hash));
    }
}



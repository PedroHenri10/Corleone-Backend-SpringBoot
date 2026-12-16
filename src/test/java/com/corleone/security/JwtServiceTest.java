package com.corleone.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SEGREDO = "segredo-de-teste-somente-para-os-testes-unitarios";
    private static final long ACESSO = 3_600_000L;
    private static final long REFRESH = 86_400_000L;

    private final JwtService service = new JwtService(SEGREDO, ACESSO, REFRESH);

    @Test
    void accessERefreshTemAssuntosEPrazosDistintos() {
        String acesso = service.generateAccessToken("caixa");
        String refresh = service.generateRefreshToken("caixa");

        DecodedJWT acessoDecodificado = JWT.decode(acesso);
        DecodedJWT refreshDecodificado = JWT.decode(refresh);

        assertEquals("caixa", acessoDecodificado.getSubject());
        assertEquals("access", acessoDecodificado.getClaim("typ").asString());
        assertEquals(ACESSO, vida(acessoDecodificado));

        assertEquals("caixa", refreshDecodificado.getSubject());
        assertEquals("refresh", refreshDecodificado.getClaim("typ").asString());
        assertEquals(REFRESH, vida(refreshDecodificado));

        DecodedJWT atalho = JWT.decode(service.generateToken("caixa"));
        assertEquals("caixa", atalho.getSubject());
        assertEquals("access", atalho.getClaim("typ").asString());
        assertEquals(ACESSO, vida(atalho));
    }

    @Test
    void cadaTipoSoEAceitoNaPropriaValidacao() {
        String acesso = service.generateAccessToken("caixa");
        String refresh = service.generateRefreshToken("caixa");

        assertTrue(service.isTokenValid(acesso));
        assertFalse(service.isRefreshTokenValid(acesso));
        assertTrue(service.isRefreshTokenValid(refresh));
        assertFalse(service.isTokenValid(refresh));
        assertEquals("caixa", service.extractUsername(acesso));
        assertEquals("caixa", service.extractUsername(refresh));
    }

    @Test
    void tokenDeOutroSegredoAssinaturaQuebradaOuTipoErradoEInvalido() {
        String acesso = service.generateAccessToken("caixa");
        JwtService outroSegredo = new JwtService(SEGREDO + "-outro", ACESSO, REFRESH);
        String tipoErrado = JWT.create()
                .withSubject("caixa")
                .withClaim("typ", "outro")
                .sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(SEGREDO));

        assertFalse(outroSegredo.isTokenValid(acesso));
        assertFalse(service.isTokenValid(acesso + "x"));
        assertFalse(service.isTokenValid(tipoErrado));
        assertFalse(service.isRefreshTokenValid(tipoErrado));
        assertFalse(service.isTokenValid("nao-e-um-jwt"));
        assertFalse(service.isTokenValid(""));
        assertThrows(JWTVerificationException.class, () -> service.extractUsername("nao-e-um-jwt"));
        assertThrows(JWTVerificationException.class, () -> outroSegredo.extractUsername(acesso));
    }

    @Test
    void tokenVencidoNaoEAceitoNemRenovaOAssunto() {
        JwtService vencido = new JwtService(SEGREDO, -1_000L, -1_000L);
        String acesso = vencido.generateAccessToken("caixa");
        String refresh = vencido.generateRefreshToken("caixa");

        assertFalse(vencido.isTokenValid(acesso));
        assertFalse(vencido.isRefreshTokenValid(refresh));
        assertThrows(JWTVerificationException.class, () -> vencido.extractUsername(refresh));
    }

    private static long vida(DecodedJWT token) {
        return token.getExpiresAtAsInstant().toEpochMilli() - token.getIssuedAtAsInstant().toEpochMilli();
    }
}

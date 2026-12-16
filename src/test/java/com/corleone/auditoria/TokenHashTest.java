package com.corleone.auditoria;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TokenHashTest {

    @Test
    void tokenAusenteOuEmBrancoNaoGeraHash() {
        assertNull(TokenHash.sha256(null));
        assertNull(TokenHash.sha256(""));
        assertNull(TokenHash.sha256("   "));
    }

    @Test
    void tokenProduzSha256HexadecimalConhecido() {
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                TokenHash.sha256("abc")
        );
    }

    @Test
    void oMesmoTokenSempreProduzOMesmoHash() {
        String hash = TokenHash.sha256("token-de-teste");

        assertEquals(64, hash.length());
        assertEquals(hash, TokenHash.sha256("token-de-teste"));
        assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                TokenHash.sha256("abc")
        );
    }
}

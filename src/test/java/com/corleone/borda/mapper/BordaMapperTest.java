package com.corleone.borda.mapper;

import com.corleone.borda.dto.BordaRequest;
import com.corleone.borda.dto.BordaResponse;
import com.corleone.borda.dto.BordaResumoResponse;
import com.corleone.borda.entity.Borda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BordaMapperTest {

    private final BordaMapper mapper = new BordaMapperImpl();

    @Test
    void entidadeNovaCopiaNomeEPrecoSemIdNemAtivo() {
        Borda entidade = mapper.toEntity(BordaRequest.builder()
                .nome("Catupiry")
                .preco(new BigDecimal("8.50"))
                .build());

        assertNull(entidade.getId());
        assertNull(entidade.getAtivo());
        assertEquals("Catupiry", entidade.getNome());
        assertEquals(new BigDecimal("8.50"), entidade.getPreco());
    }

    @Test
    void respostaCompletaEResumoExpoeOsMesmosCampos() {
        Borda borda = Borda.builder()
                .id(4)
                .nome("Catupiry")
                .preco(new BigDecimal("8.50"))
                .ativo(true)
                .build();

        BordaResponse resposta = mapper.toResponse(borda);
        BordaResumoResponse resumo = mapper.toResumoResponse(borda);

        assertEquals(4, resposta.getId());
        assertEquals("Catupiry", resposta.getNome());
        assertEquals(new BigDecimal("8.50"), resposta.getPreco());
        assertEquals(true, resposta.getAtivo());
        assertEquals(resposta.getId(), resumo.getId());
        assertEquals(resposta.getNome(), resumo.getNome());
        assertEquals(resposta.getPreco(), resumo.getPreco());
        assertEquals(resposta.getAtivo(), resumo.getAtivo());
    }

    @Test
    void atualizacaoIgnoraPrecoNuloEPreservaIdEAtivo() {
        Borda borda = Borda.builder()
                .id(4)
                .nome("Catupiry")
                .preco(new BigDecimal("8.50"))
                .ativo(true)
                .build();

        mapper.updateEntity(borda, BordaRequest.builder().nome("Cheddar").build());

        assertEquals(4, borda.getId());
        assertEquals(true, borda.getAtivo());
        assertEquals("Cheddar", borda.getNome());
        assertEquals(new BigDecimal("8.50"), borda.getPreco());
    }
}

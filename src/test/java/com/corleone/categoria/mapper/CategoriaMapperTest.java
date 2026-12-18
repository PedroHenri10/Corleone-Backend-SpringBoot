package com.corleone.categoria.mapper;

import com.corleone.categoria.dto.CategoriaRequest;
import com.corleone.categoria.dto.CategoriaResponse;
import com.corleone.categoria.dto.CategoriaResumoResponse;
import com.corleone.categoria.entity.Categoria;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CategoriaMapperTest {

    private final CategoriaMapper mapper = new CategoriaMapperImpl();

    @Test
    void entidadeNovaCopiaNomeEDescricaoSemIdNemDatas() {
        Categoria categoria = mapper.toEntity(CategoriaRequest.builder()
                .nome("Pizzas")
                .descricao("Pizzas salgadas")
                .build());

        assertNull(categoria.getId());
        assertNull(categoria.getCatAtivo());
        assertNull(categoria.getCatDtCriacao());
        assertNull(categoria.getCatDtAtualizacao());
        assertEquals("Pizzas", categoria.getCatNome());
        assertEquals("Pizzas salgadas", categoria.getCatDescricao());
    }

    @Test
    void respostaCompletaMapeiaNomesDatasEAtivo() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Categoria categoria = Categoria.builder()
                .id(4).catNome("Pizzas").catDescricao("Salgadas").catAtivo(true)
                .catDtCriacao(criacao).catDtAtualizacao(atualizacao).build();

        CategoriaResponse resposta = mapper.toResponse(categoria);

        assertEquals(4, resposta.getId());
        assertEquals("Pizzas", resposta.getNome());
        assertEquals("Salgadas", resposta.getDescricao());
        assertEquals(true, resposta.getAtivo());
        assertEquals(criacao, resposta.getDtCriacao());
        assertEquals(atualizacao, resposta.getDtAtualizacao());
    }

    @Test
    void resumoMapeiaNomeDescricaoEAtivo() {
        CategoriaResumoResponse resumo = mapper.toResumoResponse(Categoria.builder()
                .id(4).catNome("Bebidas").catDescricao("Frios").catAtivo(true).build());

        assertEquals(4, resumo.getId());
        assertEquals("Bebidas", resumo.getNome());
        assertEquals("Frios", resumo.getDescricao());
        assertEquals(true, resumo.getAtivo());
    }

    @Test
    void atualizacaoIgnoraCamposNulosEPreservaIdAtivoEDatas() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Categoria categoria = Categoria.builder()
                .id(4).catNome("Pizzas").catDescricao("Antiga").catAtivo(true)
                .catDtCriacao(criacao).catDtAtualizacao(atualizacao).build();

        mapper.updateEntity(categoria, CategoriaRequest.builder().nome("Doces").build());

        assertEquals(4, categoria.getId());
        assertEquals("Doces", categoria.getCatNome());
        assertEquals("Antiga", categoria.getCatDescricao());
        assertEquals(true, categoria.getCatAtivo());
        assertEquals(criacao, categoria.getCatDtCriacao());
        assertEquals(atualizacao, categoria.getCatDtAtualizacao());
    }
}

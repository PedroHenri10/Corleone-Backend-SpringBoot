package com.corleone.configuracao.mapper;

import com.corleone.configuracao.dto.ConfiguracaoRequest;
import com.corleone.configuracao.dto.ConfiguracaoResponse;
import com.corleone.configuracao.dto.ConfiguracaoResumoResponse;
import com.corleone.configuracao.entity.Configuracao;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfiguracaoMapperTest {

    private final ConfiguracaoMapper mapper = new ConfiguracaoMapperImpl();

    @Test
    void entidadeNovaCopiaDadosSemIdNemDatas() {
        Configuracao configuracao = mapper.toEntity(ConfiguracaoRequest.builder()
                .chave("TAXA_ENTREGA").valor("5.00").descricao("Taxa").build());

        assertEquals("TAXA_ENTREGA", configuracao.getChave());
        assertEquals("5.00", configuracao.getValor());
        assertEquals("Taxa", configuracao.getDescricao());
        org.junit.jupiter.api.Assertions.assertNull(configuracao.getId());
        org.junit.jupiter.api.Assertions.assertNull(configuracao.getDataCriacao());
        org.junit.jupiter.api.Assertions.assertNull(configuracao.getDataAtualizacao());
    }

    @Test
    void respostaCompletaMapeiaTodosOsCampos() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Configuracao configuracao = Configuracao.builder()
                .id(4).chave("TAXA").valor("5.00").descricao("Taxa")
                .dataCriacao(criacao).dataAtualizacao(atualizacao).build();

        ConfiguracaoResponse resposta = mapper.toResponse(configuracao);

        assertEquals(4, resposta.getId());
        assertEquals("TAXA", resposta.getChave());
        assertEquals("5.00", resposta.getValor());
        assertEquals("Taxa", resposta.getDescricao());
        assertEquals(criacao, resposta.getDataCriacao());
        assertEquals(atualizacao, resposta.getDataAtualizacao());
    }

    @Test
    void resumoMapeiaChaveValorEDescricao() {
        ConfiguracaoResumoResponse resumo = mapper.toResumoResponse(
                Configuracao.builder().id(4).chave("TAXA").valor("5.00").descricao("Taxa").build());

        assertEquals(4, resumo.getId());
        assertEquals("TAXA", resumo.getChave());
        assertEquals("5.00", resumo.getValor());
        assertEquals("Taxa", resumo.getDescricao());
    }

    @Test
    void atualizacaoIgnoraCamposNulosEPreservaIdEDatas() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Configuracao configuracao = Configuracao.builder()
                .id(4).chave("TAXA").valor("5.00").descricao("Antiga")
                .dataCriacao(criacao).dataAtualizacao(atualizacao).build();

        mapper.updateEntity(configuracao, ConfiguracaoRequest.builder().chave("FRETE").build());

        assertEquals(4, configuracao.getId());
        assertEquals("FRETE", configuracao.getChave());
        assertEquals("5.00", configuracao.getValor());
        assertEquals("Antiga", configuracao.getDescricao());
        assertEquals(criacao, configuracao.getDataCriacao());
        assertEquals(atualizacao, configuracao.getDataAtualizacao());
    }
}

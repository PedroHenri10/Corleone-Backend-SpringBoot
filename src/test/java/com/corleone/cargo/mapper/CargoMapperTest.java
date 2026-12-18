package com.corleone.cargo.mapper;

import com.corleone.cargo.dto.CargoRequest;
import com.corleone.cargo.dto.CargoResponse;
import com.corleone.cargo.entity.Cargo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CargoMapperTest {

    private final CargoMapper mapper = new CargoMapperImpl();

    @Test
    void entidadeNovaCopiaDadosEIgnoraIdEDatas() {
        Cargo cargo = mapper.toEntity(CargoRequest.builder()
                .nome("Gerente")
                .descricao("Gestão")
                .salarioBase(new BigDecimal("3500.00"))
                .build());

        assertNull(cargo.getId());
        assertEquals(true, cargo.getAtivo());
        assertNull(cargo.getDataCriacao());
        assertNull(cargo.getDataAtualizacao());
        assertEquals("Gerente", cargo.getNome());
        assertEquals("Gestão", cargo.getDescricao());
        assertEquals(new BigDecimal("3500.00"), cargo.getSalarioBase());
    }

    @Test
    void respostaExpoeTodosOsDadosDoCargo() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Cargo cargo = Cargo.builder()
                .id(4)
                .nome("Gerente")
                .descricao("Gestão")
                .salarioBase(new BigDecimal("3500.00"))
                .ativo(true)
                .dataCriacao(criacao)
                .dataAtualizacao(atualizacao)
                .build();

        CargoResponse resposta = mapper.toResponse(cargo);

        assertEquals(4, resposta.getId());
        assertEquals("Gerente", resposta.getNome());
        assertEquals("Gestão", resposta.getDescricao());
        assertEquals(new BigDecimal("3500.00"), resposta.getSalarioBase());
        assertEquals(true, resposta.getAtivo());
        assertEquals(criacao, resposta.getDataCriacao());
        assertEquals(atualizacao, resposta.getDataAtualizacao());
    }

    @Test
    void atualizacaoIgnoraCamposNulosEPreservaIdAtivoEDatas() {
        LocalDateTime criacao = LocalDateTime.of(2026, 9, 1, 10, 0);
        LocalDateTime atualizacao = LocalDateTime.of(2026, 9, 2, 10, 0);
        Cargo cargo = Cargo.builder()
                .id(4)
                .nome("Gerente")
                .descricao("Antiga")
                .salarioBase(new BigDecimal("3500.00"))
                .ativo(true)
                .dataCriacao(criacao)
                .dataAtualizacao(atualizacao)
                .build();

        mapper.updateEntity(cargo, CargoRequest.builder().nome("Coordenador").build());

        assertEquals(4, cargo.getId());
        assertEquals("Coordenador", cargo.getNome());
        assertEquals("Antiga", cargo.getDescricao());
        assertEquals(new BigDecimal("3500.00"), cargo.getSalarioBase());
        assertEquals(true, cargo.getAtivo());
        assertEquals(criacao, cargo.getDataCriacao());
        assertEquals(atualizacao, cargo.getDataAtualizacao());
    }
}

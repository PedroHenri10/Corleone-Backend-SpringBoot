package com.corleone.mesa.mapper;

import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
import com.corleone.mesa.entity.Mesa;
import com.corleone.shared.enums.StatusMesa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MesaMapperTest {

    private final MesaMapper mapper = new MesaMapperImpl();

    @Test
    void entidadeNovaCopiaNumeroECapacidadeSemId() {
        Mesa mesa = mapper.toEntity(MesaRequest.builder().numero(4).capacidade(6).build());

        assertNull(mesa.getId());
        assertEquals(StatusMesa.LIVRE, mesa.getStatus());
        assertEquals(true, mesa.getAtivo());
        assertEquals(4, mesa.getNumero());
        assertEquals(6, mesa.getCapacidade());
    }

    @Test
    void respostaCompletaMapeiaStatusEDatas() {
        Mesa mesa = Mesa.builder().id(10).numero(4).capacidade(6)
                .status(StatusMesa.LIVRE).ativo(true).build();

        MesaResponse resposta = mapper.toResponse(mesa);

        assertEquals(10, resposta.getId());
        assertEquals(4, resposta.getNumero());
        assertEquals(6, resposta.getCapacidade());
        assertEquals(StatusMesa.LIVRE, resposta.getStatus());
        assertEquals(true, resposta.getAtivo());
    }

    @Test
    void resumoExpoeNumeroStatusECapacidade() {
        MesaResumoResponse resumo = mapper.toResumoResponse(Mesa.builder()
                .id(10).numero(4).capacidade(6).status(StatusMesa.OCUPADA).ativo(true).build());

        assertEquals(10, resumo.getId());
        assertEquals(4, resumo.getNumero());
        assertEquals(StatusMesa.OCUPADA, resumo.getStatus());
        assertEquals(6, resumo.getCapacidade());
    }

    @Test
    void atualizacaoPreservaIdStatusEAtivoEApagaCapacidadeNula() {
        Mesa mesa = Mesa.builder().id(10).numero(4).capacidade(6)
                .status(StatusMesa.OCUPADA).ativo(true).build();

        mapper.updateEntity(mesa, MesaRequest.builder().numero(5).build());

        assertEquals(10, mesa.getId());
        assertEquals(StatusMesa.OCUPADA, mesa.getStatus());
        assertEquals(true, mesa.getAtivo());
        assertEquals(5, mesa.getNumero());
        assertNull(mesa.getCapacidade());
    }
}

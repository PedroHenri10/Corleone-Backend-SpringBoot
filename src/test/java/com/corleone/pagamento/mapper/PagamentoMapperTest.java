package com.corleone.pagamento.mapper;

import com.corleone.pagamento.dto.PagamentoRequest;
import com.corleone.pagamento.dto.PagamentoResponse;
import com.corleone.pagamento.dto.PagamentoResumoResponse;
import com.corleone.pagamento.entity.Pagamento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PagamentoMapperTest {

    private final PagamentoMapper mapper = new PagamentoMapperImpl();

    @Test
    void entidadeNovaCopiaNomeETrocoSemId() {
        Pagamento pagamento = mapper.toEntity(PagamentoRequest.builder()
                .nome("Pix").requerTroco(false).build());

        assertNull(pagamento.getId());
        assertEquals("Pix", pagamento.getNome());
        assertEquals(false, pagamento.getRequerTroco());
        assertEquals(true, pagamento.getAtivo());
    }

    @Test
    void respostaCompletaMapeiaTodosOsCampos() {
        PagamentoResponse resposta = mapper.toResponse(Pagamento.builder()
                .id(1).nome("Pix").requerTroco(false).ativo(true).build());

        assertEquals(1, resposta.getId());
        assertEquals("Pix", resposta.getNome());
        assertEquals(false, resposta.getRequerTroco());
        assertEquals(true, resposta.getAtivo());
    }

    @Test
    void resumoExpoeNomeTrocoEAtivo() {
        PagamentoResumoResponse resumo = mapper.toResumoResponse(Pagamento.builder()
                .id(1).nome("Dinheiro").requerTroco(true).ativo(false).build());

        assertEquals(1, resumo.getId());
        assertEquals("Dinheiro", resumo.getNome());
        assertEquals(true, resumo.getRequerTroco());
        assertEquals(false, resumo.getAtivo());
    }

    @Test
    void atualizacaoPreservaIdEAtivo() {
        Pagamento pagamento = Pagamento.builder().id(1).nome("Pix").requerTroco(false).ativo(false).build();

        mapper.updateEntity(pagamento, PagamentoRequest.builder().nome("Cartão").requerTroco(true).build());

        assertEquals(1, pagamento.getId());
        assertEquals(false, pagamento.getAtivo());
        assertEquals("Cartão", pagamento.getNome());
        assertEquals(true, pagamento.getRequerTroco());
    }
}

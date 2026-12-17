package com.corleone.avaliacao.mapper;

import com.corleone.avaliacao.dto.AvaliacaoRequest;
import com.corleone.avaliacao.dto.AvaliacaoResponse;
import com.corleone.avaliacao.dto.AvaliacaoResumoResponse;
import com.corleone.avaliacao.entity.Avaliacao;
import com.corleone.cliente.entity.Cliente;
import com.corleone.pedido.entity.Pedido;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AvaliacaoMapperTest {

    private final AvaliacaoMapper mapper = new AvaliacaoMapperImpl();

    @Test
    void convertePedidoEClienteSemCopiarIdNemData() {
        Pedido pedido = Pedido.builder().id(10).build();
        Cliente cliente = Cliente.builder().id(5).nome("Ana").build();
        AvaliacaoRequest request = AvaliacaoRequest.builder().nota(5).comentario("Boa").build();

        Avaliacao entidade = mapper.toEntity(request, pedido, cliente);

        assertNull(entidade.getId());
        assertNull(entidade.getDataCriacao());
        assertEquals(pedido, entidade.getPedido());
        assertEquals(cliente, entidade.getCliente());
        assertEquals(5, entidade.getNota());
        assertEquals("Boa", entidade.getComentario());
    }

    @Test
    void respostaCompletaExpoeIdsENome() {
        LocalDateTime data = LocalDateTime.of(2026, 8, 4, 20, 30);
        Avaliacao avaliacao = Avaliacao.builder()
                .id(9)
                .pedido(Pedido.builder().id(10).build())
                .cliente(Cliente.builder().id(5).nome("Ana").build())
                .nota(5)
                .comentario("Boa")
                .dataCriacao(data)
                .build();

        AvaliacaoResponse resposta = mapper.toResponse(avaliacao);

        assertEquals(9, resposta.getId());
        assertEquals(10, resposta.getPedidoId());
        assertEquals(5, resposta.getClienteId());
        assertEquals("Ana", resposta.getCliente());
        assertEquals(5, resposta.getNota());
        assertEquals("Boa", resposta.getComentario());
        assertEquals(data, resposta.getDataCriacao());
    }

    @Test
    void resumoNaoExpoeIdsDePedidoECliente() {
        AvaliacaoResumoResponse resumo = mapper.toResumoResponse(Avaliacao.builder()
                .id(9)
                .cliente(Cliente.builder().id(5).nome("Ana").build())
                .nota(4)
                .comentario("Ok")
                .build());

        assertEquals(9, resumo.getId());
        assertEquals("Ana", resumo.getCliente());
        assertEquals(4, resumo.getNota());
        assertEquals("Ok", resumo.getComentario());
    }

    @Test
    void atualizacaoIgnoraComentarioNuloEPreservaIdEData() {
        LocalDateTime data = LocalDateTime.of(2026, 8, 4, 20, 30);
        Avaliacao avaliacao = Avaliacao.builder()
                .id(9)
                .nota(2)
                .comentario("Antigo")
                .dataCriacao(data)
                .build();
        Pedido pedido = Pedido.builder().id(11).build();
        Cliente cliente = Cliente.builder().id(7).nome("Bia").build();

        mapper.updateEntity(avaliacao, AvaliacaoRequest.builder().nota(5).build(), pedido, cliente);

        assertEquals(9, avaliacao.getId());
        assertEquals(data, avaliacao.getDataCriacao());
        assertEquals("Antigo", avaliacao.getComentario());
        assertEquals(5, avaliacao.getNota());
        assertEquals(pedido, avaliacao.getPedido());
        assertEquals(cliente, avaliacao.getCliente());
    }
}

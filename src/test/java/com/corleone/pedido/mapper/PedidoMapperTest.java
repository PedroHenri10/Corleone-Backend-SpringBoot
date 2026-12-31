package com.corleone.pedido.mapper;

import com.corleone.cliente.entity.Cliente;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.mesa.entity.Mesa;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pedido.dto.PedidoRequest;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.dto.PedidoResumoResponse;
import com.corleone.pedido.entity.Pedido;
import com.corleone.shared.enums.StatusPedido;
import com.corleone.shared.enums.TipoPedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PedidoMapperTest {

    private final PedidoMapper mapper = new PedidoMapperImpl();

    @Test
    void entidadeNovaCopiaRelacionamentosEIgnoraTotais() {
        Pedido pedido = mapper.toEntity(
                PedidoRequest.builder().tipo(TipoPedido.BALCAO).observacao("sem cebola").build(),
                Cliente.builder().id(1).nome("Ana").build(),
                Funcionario.builder().funId(2).funNome("Carlos").build(),
                Mesa.builder().id(3).numero(10).build(),
                null,
                Pagamento.builder().id(5).nome("Pix").build());

        assertNull(pedido.getId());
        assertNull(pedido.getStatus());
        assertNull(pedido.getTotal());
        assertEquals(TipoPedido.BALCAO, pedido.getTipo());
        assertEquals("sem cebola", pedido.getObservacao());
        assertEquals(1, pedido.getCliente().getId());
        assertEquals(2, pedido.getFuncionario().getFunId());
        assertEquals(3, pedido.getMesa().getId());
        assertEquals(5, pedido.getPagamento().getId());
    }

    @Test
    void respostaMapeiaNomesEIdentificadores() {
        PedidoResponse resposta = mapper.toResponse(Pedido.builder()
                .id(7)
                .cliente(Cliente.builder().id(1).nome("Ana").build())
                .funcionario(Funcionario.builder().funId(2).funNome("Carlos").build())
                .mesa(Mesa.builder().id(3).numero(10).build())
                .pagamento(Pagamento.builder().id(5).nome("Pix").build())
                .tipo(TipoPedido.BALCAO)
                .status(StatusPedido.ABERTO)
                .total(new BigDecimal("20.00"))
                .build());

        assertEquals(7, resposta.getId());
        assertEquals(1, resposta.getClienteId());
        assertEquals("Ana", resposta.getCliente());
        assertEquals(2, resposta.getFuncionarioId());
        assertEquals("Carlos", resposta.getFuncionario());
        assertEquals(3, resposta.getMesaId());
        assertEquals("10", resposta.getMesa());
        assertEquals("Pix", resposta.getPagamento());
        assertEquals(StatusPedido.ABERTO, resposta.getStatus());
    }

    @Test
    void resumoExpoeClienteEFuncionario() {
        PedidoResumoResponse resumo = mapper.toResumoResponse(Pedido.builder()
                .id(7)
                .cliente(Cliente.builder().id(1).nome("Ana").build())
                .funcionario(Funcionario.builder().funId(2).funNome("Carlos").build())
                .status(StatusPedido.ABERTO)
                .build());

        assertEquals(7, resumo.getId());
        assertEquals("Ana", resumo.getCliente());
        assertEquals("Carlos", resumo.getFuncionario());
    }

    @Test
    void atualizacaoPreservaIdStatusETotais() {
        Pedido pedido = Pedido.builder().id(7).status(StatusPedido.ABERTO)
                .total(new BigDecimal("20.00")).tipo(TipoPedido.BALCAO).build();

        mapper.updateEntity(pedido, PedidoRequest.builder().tipo(TipoPedido.ENTREGA).observacao("novo").build(),
                null, Funcionario.builder().funId(8).funNome("Lia").build(), null, null, null);

        assertEquals(7, pedido.getId());
        assertEquals(StatusPedido.ABERTO, pedido.getStatus());
        assertEquals(new BigDecimal("20.00"), pedido.getTotal());
        assertEquals(TipoPedido.ENTREGA, pedido.getTipo());
        assertEquals("novo", pedido.getObservacao());
        assertEquals(8, pedido.getFuncionario().getFunId());
    }
}

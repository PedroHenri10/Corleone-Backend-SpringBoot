package com.corleone.pedido.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pedido.dto.HistoricoPedidoRequest;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.pedido.validator.PedidoValidator;
import com.corleone.shared.enums.StatusPedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceStatusTest {

    @Mock PedidoRepository repository;
    @Mock PedidoMapper mapper;
    @Mock PedidoValidator validator;
    @Mock HistoricoPedidoService historicoPedidoService;
    @Mock ItemPedidoService itemPedidoService;
    @InjectMocks PedidoService service;

    @Test
    void cancelarRegistraHistoricoEAlteraStatus() {
        Pedido pedido = Pedido.builder().id(7).status(StatusPedido.ABERTO).build();
        when(validator.validarPedidoParaAtualizacao(7)).thenReturn(pedido);
        when(repository.save(pedido)).thenReturn(pedido);
        when(mapper.toResponse(pedido)).thenReturn(PedidoResponse.builder().id(7).status(StatusPedido.CANCELADO).build());

        service.cancelar(7);

        assertEquals(StatusPedido.CANCELADO, pedido.getStatus());
        verify(validator).validarPedidoCancelavel(pedido);
        verify(validator).validarTransicaoStatus(StatusPedido.ABERTO, StatusPedido.CANCELADO);
        verify(historicoPedidoService).registrar(eq(7), any(HistoricoPedidoRequest.class),
                eq("ABERTO"), eq("CANCELADO"));
    }

    @Test
    void finalizarUsaRegraEspecificaDeFinalizacao() {
        Pedido pedido = Pedido.builder().id(7).status(StatusPedido.PRONTO).build();
        when(validator.validarPedidoParaAtualizacao(7)).thenReturn(pedido);
        when(repository.save(pedido)).thenReturn(pedido);
        when(mapper.toResponse(pedido)).thenReturn(PedidoResponse.builder().id(7).status(StatusPedido.FINALIZADO).build());

        service.finalizar(7);

        assertEquals(StatusPedido.FINALIZADO, pedido.getStatus());
        verify(validator).validarPedidoFinalizavel(pedido);
        verify(validator).validarTransicaoStatus(StatusPedido.PRONTO, StatusPedido.FINALIZADO);
    }

    @Test
    void alterarStatusParaPreparoUsaRegraDeEdicao() {
        Pedido pedido = Pedido.builder().id(7).status(StatusPedido.ABERTO).build();
        when(validator.validarPedidoParaAtualizacao(7)).thenReturn(pedido);
        when(repository.save(pedido)).thenReturn(pedido);
        when(mapper.toResponse(pedido)).thenReturn(PedidoResponse.builder().status(StatusPedido.EM_PREPARO).build());

        service.alterarStatus(7, StatusPedido.EM_PREPARO);

        assertEquals(StatusPedido.EM_PREPARO, pedido.getStatus());
        verify(validator).validarPedidoEditavel(pedido);
        verify(historicoPedidoService).registrar(eq(7), any(HistoricoPedidoRequest.class),
                eq("ABERTO"), eq("EM_PREPARO"));
    }

    @Test
    void transicaoInvalidaNaoGravaNemRegistraHistorico() {
        Pedido pedido = Pedido.builder().id(7).status(StatusPedido.ABERTO).build();
        when(validator.validarPedidoParaAtualizacao(7)).thenReturn(pedido);
        doThrow(new BusinessException(ErrorEnum.STATUS_PEDIDO_INVALIDO))
                .when(validator).validarTransicaoStatus(StatusPedido.ABERTO, StatusPedido.FINALIZADO);

        assertEquals(ErrorEnum.STATUS_PEDIDO_INVALIDO, assertThrows(BusinessException.class,
                () -> service.alterarStatus(7, StatusPedido.FINALIZADO)).getErrorEnum());
        verify(repository, never()).save(any());
        verify(historicoPedidoService, never()).registrar(any(), any(), any(), any());
    }
}

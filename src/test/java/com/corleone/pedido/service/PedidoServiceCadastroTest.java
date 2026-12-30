package com.corleone.pedido.service;

import com.corleone.cliente.entity.Cliente;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.pedido.dto.PedidoRequest;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.pedido.validator.PedidoValidator;
import com.corleone.shared.enums.StatusPedido;
import com.corleone.shared.enums.TipoPedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceCadastroTest {

    @Mock PedidoRepository repository;
    @Mock PedidoMapper mapper;
    @Mock PedidoValidator validator;
    @Mock HistoricoPedidoService historicoPedidoService;
    @Mock ItemPedidoService itemPedidoService;
    @InjectMocks PedidoService service;

    @Test
    void criarAbrePedidoComTotaisZeradosECriaItens() {
        PedidoRequest request = PedidoRequest.builder().funcionarioId(2).clienteId(1).tipo(TipoPedido.BALCAO).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        Cliente cliente = Cliente.builder().id(1).ativo(true).build();
        Pedido pedido = Pedido.builder().build();
        PedidoResponse resposta = PedidoResponse.builder().id(7).status(StatusPedido.ABERTO).build();
        when(validator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(validator.validarClienteAtivo(1)).thenReturn(cliente);
        when(mapper.toEntity(request, cliente, funcionario, null, null, null)).thenReturn(pedido);
        when(repository.save(pedido)).thenAnswer(invocacao -> {
            Pedido salva = invocacao.getArgument(0);
            salva.setId(7);
            return salva;
        });
        when(itemPedidoService.criarItens(pedido, request.getItens())).thenReturn(List.of());
        when(mapper.toResponse(pedido)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals(StatusPedido.ABERTO, pedido.getStatus());
        assertEquals(new BigDecimal("0.00"), pedido.getSubtotal());
        assertEquals(new BigDecimal("0.00"), pedido.getTotal());
        verify(itemPedidoService).criarItens(pedido, request.getItens());
        verify(historicoPedidoService, never()).registrar(any(), any(), any(), any());
    }

    @Test
    void criarNaoGravaQuandoFuncionarioEstaInativo() {
        PedidoRequest request = PedidoRequest.builder().funcionarioId(2).tipo(TipoPedido.BALCAO).build();
        when(validator.validarFuncionarioAtivo(2)).thenThrow(new BusinessException(ErrorEnum.FUNCIONARIO_INATIVO));

        assertEquals(ErrorEnum.FUNCIONARIO_INATIVO, assertThrows(BusinessException.class,
                () -> service.criar(request)).getErrorEnum());
        verify(repository, never()).save(any());
        verify(itemPedidoService, never()).criarItens(any(), any());
    }

    @Test
    void atualizarRegravaRelacionamentosSemCriarItens() {
        PedidoRequest request = PedidoRequest.builder().funcionarioId(8).tipo(TipoPedido.ENTREGA).build();
        Pedido existente = Pedido.builder().id(7).status(StatusPedido.ABERTO).build();
        Funcionario funcionario = Funcionario.builder().funId(8).funAtivo(true).build();
        PedidoResponse resposta = PedidoResponse.builder().id(7).build();
        when(validator.validarPedidoParaAtualizacao(7)).thenReturn(existente);
        when(validator.validarFuncionarioAtivo(8)).thenReturn(funcionario);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(7, request));

        verify(validator).validarPedidoEditavel(existente);
        verify(mapper).updateEntity(existente, request, null, funcionario, null, null, null);
        verify(itemPedidoService, never()).criarItens(any(), any());
    }
}

package com.corleone.avaliacao.service;

import com.corleone.avaliacao.dto.AvaliacaoFilter;
import com.corleone.avaliacao.dto.AvaliacaoRequest;
import com.corleone.avaliacao.dto.AvaliacaoResponse;
import com.corleone.avaliacao.dto.AvaliacaoResumoResponse;
import com.corleone.avaliacao.entity.Avaliacao;
import com.corleone.avaliacao.mapper.AvaliacaoMapper;
import com.corleone.avaliacao.repository.AvaliacaoRepository;
import com.corleone.avaliacao.validator.AvaliacaoValidator;
import com.corleone.cliente.entity.Cliente;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pedido.entity.Pedido;
import com.corleone.shared.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock AvaliacaoRepository repository;
    @Mock AvaliacaoMapper mapper;
    @Mock AvaliacaoValidator validator;
    @InjectMocks AvaliacaoService service;

    @Test
    void criarGravaAvaliacaoComDataDeSaoPaulo() {
        AvaliacaoRequest request = pedido();
        Pedido pedido = Pedido.builder().id(10).build();
        Cliente cliente = Cliente.builder().id(5).nome("Ana").build();
        Avaliacao entidade = Avaliacao.builder().nota(5).comentario("Boa").build();
        AvaliacaoResponse resposta = AvaliacaoResponse.builder().id(9).nota(5).build();
        when(validator.validarPedido(10)).thenReturn(pedido);
        when(validator.validarCliente(5)).thenReturn(cliente);
        when(mapper.toEntity(request, pedido, cliente)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            Avaliacao salva = invocacao.getArgument(0);
            salva.setId(9);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        AvaliacaoResponse resultado = service.criar(request);

        assertSame(resposta, resultado);
        assertEquals(9, entidade.getId());
        assertFalse(entidade.getDataCriacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarNota(5);
        verify(validator).validarPedidoJaAvaliado(10);
        verify(validator).validarClienteDoPedido(pedido, cliente);
    }

    @Test
    void criarParaNaNotaInvalidaAntesDeConsultarDuplicidade() {
        doThrow(new BusinessException(ErrorEnum.NOTA_INVALIDA)).when(validator).validarNota(0);

        assertEquals(ErrorEnum.NOTA_INVALIDA, assertThrows(BusinessException.class,
                () -> service.criar(AvaliacaoRequest.builder().pedidoId(10).clienteId(5).nota(0).build())).getErrorEnum());

        verify(validator, never()).validarPedidoJaAvaliado(any());
        verify(repository, never()).save(any());
    }

    @Test
    void atualizarRegravaPedidoClienteENota() {
        AvaliacaoRequest request = pedido();
        Avaliacao existente = Avaliacao.builder().id(9).nota(2).build();
        Pedido pedido = Pedido.builder().id(10).build();
        Cliente cliente = Cliente.builder().id(5).nome("Ana").build();
        AvaliacaoResponse resposta = AvaliacaoResponse.builder().id(9).nota(5).build();
        when(validator.validarAvaliacao(9)).thenReturn(existente);
        when(validator.validarPedido(10)).thenReturn(pedido);
        when(validator.validarCliente(5)).thenReturn(cliente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(9, request));

        verify(mapper).updateEntity(existente, request, pedido, cliente);
        verify(validator).validarPedidoJaAvaliadoAtualizacao(9, 10);
        verify(validator, never()).validarPedidoJaAvaliado(10);
    }

    @Test
    void atualizarNaoSalvaQuandoOPedidoJaPertenceAOutraAvaliacao() {
        Avaliacao existente = Avaliacao.builder().id(9).build();
        when(validator.validarAvaliacao(9)).thenReturn(existente);
        when(validator.validarPedido(10)).thenReturn(Pedido.builder().id(10).build());
        when(validator.validarCliente(5)).thenReturn(Cliente.builder().id(5).build());
        doThrow(new BusinessException(ErrorEnum.PEDIDO_JA_AVALIADO))
                .when(validator).validarPedidoJaAvaliadoAtualizacao(9, 10);

        assertEquals(ErrorEnum.PEDIDO_JA_AVALIADO, assertThrows(BusinessException.class,
                () -> service.atualizar(9, pedido())).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveAAvaliacaoExistente() {
        Avaliacao existente = Avaliacao.builder().id(9).build();
        AvaliacaoResponse resposta = AvaliacaoResponse.builder().id(9).build();
        when(validator.validarAvaliacao(9)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(9));
    }

    @Test
    void listarEncaminhaFiltroEPaginaSemReordenar() {
        AvaliacaoFilter filtro = AvaliacaoFilter.builder().nota(5).build();
        Pageable pagina = PageRequest.of(2, 10);
        when(repository.findAll(any(Specification.class), eq(pagina)))
                .thenReturn(new PageImpl<>(List.of(Avaliacao.builder().id(1).nota(5).build())));
        when(mapper.toResumoResponse(any())).thenReturn(AvaliacaoResumoResponse.builder().id(1).nota(5).build());

        Page<AvaliacaoResumoResponse> resultado = service.listar(filtro, pagina);

        assertEquals(1, resultado.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void excluirRemoveORegistroEncontrado() {
        Avaliacao existente = Avaliacao.builder().id(9).build();
        when(validator.validarAvaliacao(9)).thenReturn(existente);

        service.excluir(9);

        verify(repository).delete(existente);
        verify(repository, never()).save(any());
    }

    private static AvaliacaoRequest pedido() {
        return AvaliacaoRequest.builder().pedidoId(10).clienteId(5).nota(5).comentario("Boa").build();
    }
}

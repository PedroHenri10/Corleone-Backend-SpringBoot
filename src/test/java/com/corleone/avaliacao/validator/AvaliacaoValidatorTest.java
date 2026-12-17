package com.corleone.avaliacao.validator;

import com.corleone.avaliacao.entity.Avaliacao;
import com.corleone.avaliacao.repository.AvaliacaoRepository;
import com.corleone.cliente.entity.Cliente;
import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AvaliacaoValidatorTest {

    private final AvaliacaoRepository repository = mock(AvaliacaoRepository.class);
    private final PedidoRepository pedidoRepository = mock(PedidoRepository.class);
    private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
    private final AvaliacaoValidator validator = new AvaliacaoValidator(repository, pedidoRepository, clienteRepository);

    @Test
    void avaliacaoPedidoEClienteInexistentesUsamOErroDoProjeto() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        when(pedidoRepository.findById(2)).thenReturn(Optional.empty());
        when(clienteRepository.findById(3)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.AVALIACAO_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarAvaliacao(1)).getErrorEnum());
        assertEquals(ErrorEnum.PEDIDO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarPedido(2)).getErrorEnum());
        assertEquals(ErrorEnum.CLIENTE_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCliente(3)).getErrorEnum());
    }

    @Test
    void registrosExistentesSaoDevolvidos() {
        Avaliacao avaliacao = Avaliacao.builder().id(1).build();
        Pedido pedido = Pedido.builder().id(2).build();
        Cliente cliente = Cliente.builder().id(3).nome("Ana").build();
        when(repository.findById(1)).thenReturn(Optional.of(avaliacao));
        when(pedidoRepository.findById(2)).thenReturn(Optional.of(pedido));
        when(clienteRepository.findById(3)).thenReturn(Optional.of(cliente));

        assertSame(avaliacao, validator.validarAvaliacao(1));
        assertSame(pedido, validator.validarPedido(2));
        assertSame(cliente, validator.validarCliente(3));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, 6, -1})
    void notaForaDeUmACincoEInvalida(Integer nota) {
        assertEquals(ErrorEnum.NOTA_INVALIDA, assertThrows(BusinessException.class,
                () -> validator.validarNota(nota)).getErrorEnum());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 5})
    void notaNosLimitesEAceita(int nota) {
        validator.validarNota(nota);
    }

    @Test
    void clienteDiferenteDoPedidoERecusado() {
        Cliente doPedido = Cliente.builder().id(5).nome("Ana").build();
        Cliente outro = Cliente.builder().id(8).nome("Bia").build();
        Pedido pedido = Pedido.builder().id(10).cliente(doPedido).build();

        assertEquals(ErrorEnum.REQUEST_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarClienteDoPedido(pedido, outro)).getErrorEnum());
    }

    @Test
    void clienteIgualOuPedidoSemClienteEAceito() {
        Cliente cliente = Cliente.builder().id(5).nome("Ana").build();
        validator.validarClienteDoPedido(Pedido.builder().id(10).cliente(cliente).build(), cliente);
        validator.validarClienteDoPedido(Pedido.builder().id(11).build(), cliente);
    }

    @Test
    void pedidoJaAvaliadoBloqueiaNovoCadastro() {
        when(repository.existsByPedidoId(10)).thenReturn(true);

        assertEquals(ErrorEnum.PEDIDO_JA_AVALIADO, assertThrows(BusinessException.class,
                () -> validator.validarPedidoJaAvaliado(10)).getErrorEnum());
        verify(repository).existsByPedidoId(10);
    }

    @Test
    void pedidoSemAvaliacaoPodeSerCadastrado() {
        when(repository.existsByPedidoId(10)).thenReturn(false);

        validator.validarPedidoJaAvaliado(10);
    }

    @Test
    void atualizacaoRecusaQuandoOutraAvaliacaoJaUsaOPedido() {
        when(repository.findByPedidoId(10)).thenReturn(Optional.of(Avaliacao.builder().id(4).build()));

        assertEquals(ErrorEnum.PEDIDO_JA_AVALIADO, assertThrows(BusinessException.class,
                () -> validator.validarPedidoJaAvaliadoAtualizacao(9, 10)).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaOProprioPedidoOuPedidoLivre() {
        when(repository.findByPedidoId(10)).thenReturn(Optional.of(Avaliacao.builder().id(9).build()));
        when(repository.findByPedidoId(11)).thenReturn(Optional.empty());

        validator.validarPedidoJaAvaliadoAtualizacao(9, 10);
        validator.validarPedidoJaAvaliadoAtualizacao(9, 11);
    }
}

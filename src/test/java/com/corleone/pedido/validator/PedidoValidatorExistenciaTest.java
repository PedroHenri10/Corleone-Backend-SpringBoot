package com.corleone.pedido.validator;

import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.cupom.repository.CupomRepository;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PedidoValidatorExistenciaTest {

    private final PedidoRepository repository = mock(PedidoRepository.class);
    private final PedidoValidator validator = new PedidoValidator(
            repository, mock(ClienteRepository.class), mock(FuncionarioRepository.class),
            mock(MesaRepository.class), mock(CupomRepository.class), mock(PagamentoRepository.class));

    @Test
    void pedidoInexistenteUsaOErroDoProjeto() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        when(repository.buscarParaAtualizacao(1)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.PEDIDO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarPedido(1)).getErrorEnum());
        assertEquals(ErrorEnum.PEDIDO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarPedidoParaAtualizacao(1)).getErrorEnum());
    }

    @Test
    void pedidoExistenteEDevolvido() {
        Pedido pedido = Pedido.builder().id(1).build();
        when(repository.findById(1)).thenReturn(Optional.of(pedido));
        when(repository.buscarParaAtualizacao(1)).thenReturn(Optional.of(pedido));

        assertSame(pedido, validator.validarPedido(1));
        assertSame(pedido, validator.validarPedidoParaAtualizacao(1));
    }
}

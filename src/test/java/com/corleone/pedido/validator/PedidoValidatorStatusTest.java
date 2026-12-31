package com.corleone.pedido.validator;

import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.cupom.repository.CupomRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.shared.enums.StatusPedido;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class PedidoValidatorStatusTest {

    private final PedidoValidator validator = new PedidoValidator(
            mock(PedidoRepository.class), mock(ClienteRepository.class), mock(FuncionarioRepository.class),
            mock(MesaRepository.class), mock(CupomRepository.class), mock(PagamentoRepository.class));

    @Test
    void pedidoFinalizadoNaoEEditavel() {
        Pedido pedido = Pedido.builder().id(1).status(StatusPedido.FINALIZADO).build();

        assertEquals(ErrorEnum.PEDIDO_NAO_EDITAVEL, assertThrows(BusinessException.class,
                () -> validator.validarPedidoEditavel(pedido)).getErrorEnum());
    }

    @Test
    void soAbertoPreparoeProntoPodemSerCancelados() {
        Pedido finalizado = Pedido.builder().id(1).status(StatusPedido.FINALIZADO).build();
        Pedido emEntrega = Pedido.builder().id(2).status(StatusPedido.EM_ENTREGA).build();

        assertEquals(ErrorEnum.PEDIDO_NAO_CANCELAVEL, assertThrows(BusinessException.class,
                () -> validator.validarPedidoCancelavel(finalizado)).getErrorEnum());
        assertEquals(ErrorEnum.PEDIDO_NAO_CANCELAVEL, assertThrows(BusinessException.class,
                () -> validator.validarPedidoCancelavel(emEntrega)).getErrorEnum());
    }

    @Test
    void soProntoEEmEntregaPodemSerFinalizados() {
        Pedido aberto = Pedido.builder().id(1).status(StatusPedido.ABERTO).build();

        assertEquals(ErrorEnum.PEDIDO_NAO_FINALIZAVEL, assertThrows(BusinessException.class,
                () -> validator.validarPedidoFinalizavel(aberto)).getErrorEnum());
    }

    @Test
    void transicaoInvalidaUsaErroDeStatus() {
        assertEquals(ErrorEnum.STATUS_PEDIDO_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarTransicaoStatus(StatusPedido.ABERTO, StatusPedido.FINALIZADO)).getErrorEnum());
        assertEquals(ErrorEnum.STATUS_PEDIDO_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarTransicaoStatus(null, StatusPedido.EM_PREPARO)).getErrorEnum());
    }

    @Test
    void transicoesValidasPassam() {
        validator.validarPedidoEditavel(Pedido.builder().status(StatusPedido.ABERTO).build());
        validator.validarPedidoCancelavel(Pedido.builder().status(StatusPedido.ABERTO).build());
        validator.validarPedidoFinalizavel(Pedido.builder().status(StatusPedido.PRONTO).build());
        validator.validarTransicaoStatus(StatusPedido.ABERTO, StatusPedido.EM_PREPARO);
        validator.validarTransicaoStatus(StatusPedido.PRONTO, StatusPedido.FINALIZADO);
    }
}

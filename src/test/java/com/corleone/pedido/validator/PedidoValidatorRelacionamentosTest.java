package com.corleone.pedido.validator;

import com.corleone.cliente.entity.Cliente;
import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.cupom.entity.Cupom;
import com.corleone.cupom.repository.CupomRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pedido.repository.PedidoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PedidoValidatorRelacionamentosTest {

    private final ClienteRepository clientes = mock(ClienteRepository.class);
    private final FuncionarioRepository funcionarios = mock(FuncionarioRepository.class);
    private final MesaRepository mesas = mock(MesaRepository.class);
    private final CupomRepository cupons = mock(CupomRepository.class);
    private final PagamentoRepository pagamentos = mock(PagamentoRepository.class);
    private final PedidoValidator validator = new PedidoValidator(
            mock(PedidoRepository.class), clientes, funcionarios, mesas, cupons, pagamentos);

    @Test
    void recursosInexistentesUsamErrosEspecificos() {
        when(clientes.findById(1)).thenReturn(Optional.empty());
        when(funcionarios.findById(2)).thenReturn(Optional.empty());
        when(mesas.findById(3)).thenReturn(Optional.empty());
        when(cupons.findById(4)).thenReturn(Optional.empty());
        when(pagamentos.findById(5)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CLIENTE_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarClienteAtivo(1)).getErrorEnum());
        assertEquals(ErrorEnum.FUNCIONARIO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarFuncionarioAtivo(2)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarMesaAtiva(3)).getErrorEnum());
        assertEquals(ErrorEnum.CUPOM_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCupomAtivo(4)).getErrorEnum());
        assertEquals(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarPagamentoAtivo(5)).getErrorEnum());
    }

    @Test
    void recursosInativosNaoPodemSerUsadosNoPedido() {
        when(clientes.findById(1)).thenReturn(Optional.of(Cliente.builder().id(1).ativo(false).build()));
        when(funcionarios.findById(2)).thenReturn(Optional.of(Funcionario.builder().funId(2).funAtivo(false).build()));
        when(mesas.findById(3)).thenReturn(Optional.of(Mesa.builder().id(3).ativo(false).build()));
        when(cupons.findById(4)).thenReturn(Optional.of(Cupom.builder().id(4).ativo(false).build()));
        when(pagamentos.findById(5)).thenReturn(Optional.of(Pagamento.builder().id(5).ativo(false).build()));

        assertEquals(ErrorEnum.CLIENTE_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarClienteAtivo(1)).getErrorEnum());
        assertEquals(ErrorEnum.FUNCIONARIO_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarFuncionarioAtivo(2)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_INATIVA, assertThrows(BusinessException.class,
                () -> validator.validarMesaAtiva(3)).getErrorEnum());
        assertEquals(ErrorEnum.CUPOM_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarCupomAtivo(4)).getErrorEnum());
        assertEquals(ErrorEnum.PAGAMENTO_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarPagamentoAtivo(5)).getErrorEnum());
    }

    @Test
    void recursosAtivosSaoDevolvidos() {
        Cliente cliente = Cliente.builder().id(1).ativo(true).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        Mesa mesa = Mesa.builder().id(3).ativo(true).build();
        Cupom cupom = Cupom.builder().id(4).ativo(true).build();
        Pagamento pagamento = Pagamento.builder().id(5).ativo(true).build();
        when(clientes.findById(1)).thenReturn(Optional.of(cliente));
        when(funcionarios.findById(2)).thenReturn(Optional.of(funcionario));
        when(mesas.findById(3)).thenReturn(Optional.of(mesa));
        when(cupons.findById(4)).thenReturn(Optional.of(cupom));
        when(pagamentos.findById(5)).thenReturn(Optional.of(pagamento));

        assertSame(cliente, validator.validarClienteAtivo(1));
        assertSame(funcionario, validator.validarFuncionarioAtivo(2));
        assertSame(mesa, validator.validarMesaAtiva(3));
        assertSame(cupom, validator.validarCupomAtivo(4));
        assertSame(pagamento, validator.validarPagamentoAtivo(5));
    }
}

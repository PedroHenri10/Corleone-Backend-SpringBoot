package com.corleone.pedido.validator;

import com.corleone.cliente.entity.Cliente;
import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.cupom.entity.Cupom;
import com.corleone.cupom.repository.CupomRepository;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.enums.StatusPedido;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PedidoValidator {

    private final PedidoRepository repository;
    private final ClienteRepository clienteRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final MesaRepository mesaRepository;
    private final CupomRepository cupomRepository;
    private final PagamentoRepository pagamentoRepository;

    public Pedido validarPedido(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.PEDIDO_NAO_ENCONTRADO));
    }

    public Cliente validarCliente(Integer id) {
        return clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.CLIENTE_NAO_ENCONTRADO));
    }

    public Cliente validarClienteAtivo(Integer id) {
        Cliente cliente = validarCliente(id);
        if (!Boolean.TRUE.equals(cliente.getAtivo())) {
            throw new BusinessException(ErrorEnum.CLIENTE_INATIVO);
        }
        return cliente;
    }

    public Funcionario validarFuncionario(Integer id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.FUNCIONARIO_NAO_ENCONTRADO));
    }

    public Funcionario validarFuncionarioAtivo(Integer id) {
        Funcionario funcionario = validarFuncionario(id);
        if (!Boolean.TRUE.equals(funcionario.getFunAtivo())) {
            throw new BusinessException(ErrorEnum.FUNCIONARIO_INATIVO);
        }
        return funcionario;
    }

    public Mesa validarMesa(Integer id) {
        return mesaRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.MESA_NAO_ENCONTRADA));
    }

    public Mesa validarMesaAtiva(Integer id) {
        Mesa mesa = validarMesa(id);
        if (!Boolean.TRUE.equals(mesa.getAtivo())) {
            throw new BusinessException(ErrorEnum.MESA_INATIVA);
        }
        return mesa;
    }

    public Cupom validarCupom(Integer id) {
        return cupomRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.CUPOM_NAO_ENCONTRADO));
    }

    public Cupom validarCupomAtivo(Integer id) {
        Cupom cupom = validarCupom(id);
        if (!Boolean.TRUE.equals(cupom.getAtivo())) {
            throw new BusinessException(ErrorEnum.CUPOM_INATIVO);
        }
        return cupom;
    }

    public Pagamento validarPagamento(Integer id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO));
    }

    public Pagamento validarPagamentoAtivo(Integer id) {
        Pagamento pagamento = validarPagamento(id);
        if (!Boolean.TRUE.equals(pagamento.getAtivo())) {
            throw new BusinessException(ErrorEnum.PAGAMENTO_INATIVO);
        }
        return pagamento;
    }

    public void validarPedidoEditavel(Pedido pedido) {
        if (pedido.getStatus() == null) {
            throw new BusinessException(ErrorEnum.STATUS_PEDIDO_INVALIDO);
        }
        if (StatusPedido.FINALIZADO.equals(pedido.getStatus())
                || StatusPedido.CANCELADO.equals(pedido.getStatus())) {

            throw new BusinessException(ErrorEnum.PEDIDO_NAO_EDITAVEL);
        }
    }

    public void validarPedidoCancelavel(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.ABERTO
                && pedido.getStatus() != StatusPedido.EM_PREPARO
                && pedido.getStatus() != StatusPedido.PRONTO) {
            throw new BusinessException(ErrorEnum.PEDIDO_NAO_CANCELAVEL);
        }
    }

    public void validarPedidoFinalizavel(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.PRONTO
                && pedido.getStatus() != StatusPedido.EM_ENTREGA) {
            throw new BusinessException(ErrorEnum.PEDIDO_NAO_FINALIZAVEL);
        }
    }

    public void validarTransicaoStatus(StatusPedido atual, StatusPedido novo) {
        if (atual == null || novo == null) {
            throw new BusinessException(ErrorEnum.STATUS_PEDIDO_INVALIDO);
        }
        boolean permitida = switch (atual) {
            case ABERTO -> novo == StatusPedido.EM_PREPARO || novo == StatusPedido.CANCELADO;
            case EM_PREPARO -> novo == StatusPedido.PRONTO || novo == StatusPedido.CANCELADO;
            case PRONTO -> novo == StatusPedido.EM_ENTREGA
                    || novo == StatusPedido.FINALIZADO
                    || novo == StatusPedido.CANCELADO;
            case EM_ENTREGA -> novo == StatusPedido.FINALIZADO;
            case FINALIZADO, CANCELADO -> false;
        };
        if (!permitida) {
            throw new BusinessException(ErrorEnum.STATUS_PEDIDO_INVALIDO);
        }
    }
}
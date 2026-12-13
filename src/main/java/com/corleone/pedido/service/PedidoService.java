package com.corleone.pedido.service;

import com.corleone.pedido.dto.HistoricoPedidoRequest;
import com.corleone.pedido.dto.PedidoFilter;
import com.corleone.pedido.dto.PedidoRequest;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.dto.PedidoResumoResponse;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.pedido.specification.PedidoSpecification;
import com.corleone.pedido.validator.PedidoValidator;
import com.corleone.shared.enums.StatusPedido;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoService {

    private final PedidoRepository repository;
    private final PedidoMapper mapper;
    private final PedidoValidator validator;
    private final HistoricoPedidoService historicoPedidoService;
    private final ItemPedidoService itemPedidoService;

    public PedidoResponse criar(PedidoRequest request) {
        var funcionario = validator.validarFuncionarioAtivo(request.getFuncionarioId());

        var cliente = request.getClienteId() != null
                ? validator.validarClienteAtivo(request.getClienteId())
                : null;

        var mesa = request.getMesaId() != null
                ? validator.validarMesaAtiva(request.getMesaId())
                : null;

        var cupom = request.getCupomId() != null
                ? validator.validarCupomAtivo(request.getCupomId())
                : null;

        var pagamento = request.getPagamentoId() != null
                ? validator.validarPagamentoAtivo(request.getPagamentoId())
                : null;

        Pedido pedido = mapper.toEntity(
                request, cliente, funcionario, mesa, cupom, pagamento
        );

        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);
        BigDecimal zero = BigDecimal.ZERO.setScale(2);

        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setDataCriacao(agora);
        pedido.setDataAtualizacao(agora);
        pedido.setSubtotal(zero);
        pedido.setDesconto(zero);
        pedido.setTaxaEntrega(zero);
        pedido.setTotal(zero);

        pedido = repository.save(pedido);
        pedido.setItens(itemPedidoService.criarItens(pedido, request.getItens()));

        return mapper.toResponse(pedido);
    }

    public PedidoResponse atualizar(Integer id, PedidoRequest request) {
        Pedido pedido = validator.validarPedidoParaAtualizacao(id);
        validator.validarPedidoEditavel(pedido);

        var funcionario = validator.validarFuncionarioAtivo(request.getFuncionarioId());

        var cliente = request.getClienteId() != null
                ? validator.validarClienteAtivo(request.getClienteId())
                : null;

        var mesa = request.getMesaId() != null
                ? validator.validarMesaAtiva(request.getMesaId())
                : null;

        var cupom = request.getCupomId() != null
                ? validator.validarCupomAtivo(request.getCupomId())
                : null;

        var pagamento = request.getPagamentoId() != null
                ? validator.validarPagamentoAtivo(request.getPagamentoId())
                : null;

        mapper.updateEntity(
                pedido, request, cliente, funcionario, mesa, cupom, pagamento
        );

        pedido.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        pedido = repository.save(pedido);

        return mapper.toResponse(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Integer id) {
        return mapper.toResponse(validator.validarPedido(id));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResumoResponse> listar(PedidoFilter filtro, Pageable pageable) {

        Pageable ordenado = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "dataCriacao"));
        return repository.findAll(PedidoSpecification.filtro(filtro), ordenado).map(mapper::toResumoResponse);
    }

    public PedidoResponse cancelar(Integer id) {
        return alterarStatus(id, StatusPedido.CANCELADO);
    }

    public PedidoResponse finalizar(Integer id) {
        return alterarStatus(id, StatusPedido.FINALIZADO);
    }

    public PedidoResponse alterarStatus(Integer id, StatusPedido status) {
        Pedido pedido = validator.validarPedidoParaAtualizacao(id);
        if (status == StatusPedido.CANCELADO) {
            validator.validarPedidoCancelavel(pedido);
        } else if (status == StatusPedido.FINALIZADO) {
            validator.validarPedidoFinalizavel(pedido);
        } else {
            validator.validarPedidoEditavel(pedido);
        }

        validator.validarTransicaoStatus(pedido.getStatus(), status);
        alterarStatusInterno(pedido, status);

        return mapper.toResponse(repository.save(pedido));
    }

    private void alterarStatusInterno(Pedido pedido, StatusPedido novoStatus) {
        StatusPedido statusAnterior = pedido.getStatus();

        pedido.setStatus(novoStatus);
        pedido.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        historicoPedidoService.registrar(
                pedido.getId(),
                HistoricoPedidoRequest.builder().build(),
                statusAnterior.name(),
                novoStatus.name()
        );
    }
}
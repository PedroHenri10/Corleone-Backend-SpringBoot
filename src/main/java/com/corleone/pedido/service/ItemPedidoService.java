package com.corleone.pedido.service;

import com.corleone.pedido.dto.ItemPedidoFilter;
import com.corleone.pedido.dto.ItemPedidoRequest;
import com.corleone.pedido.dto.ItemPedidoResponse;
import com.corleone.pedido.dto.ItemPedidoResumoResponse;
import com.corleone.pedido.entity.ItemPedido;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.ItemPedidoRepository;
import com.corleone.pedido.specification.ItemPedidoSpecification;
import com.corleone.pedido.validator.ItemPedidoValidator;
import com.corleone.pedido.validator.PedidoValidator;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ItemPedidoService {

    private static final BigDecimal DESCONTO_ZERO = BigDecimal.ZERO.setScale(2);

    private final ItemPedidoRepository repository;
    private final PedidoMapper mapper;
    private final ItemPedidoValidator validator;
    private final PedidoValidator pedidoValidator;

    public ItemPedidoResponse criar(Integer pedidoId, ItemPedidoRequest request) {
        Pedido pedido = pedidoValidator.validarPedidoParaAtualizacao(pedidoId);
        pedidoValidator.validarPedidoEditavel(pedido);

        ItemPedido item = salvarItem(pedido, request);
        atualizarTotais(pedido);
        return mapper.toItemResponse(item);
    }

    // O pedido recém-inserido ainda pertence exclusivamente à transação de criação.
    List<ItemPedido> criarItens(Pedido pedido, List<ItemPedidoRequest> requests) {
        List<ItemPedido> itens = new ArrayList<>();
        if (requests == null || requests.isEmpty()) {
            return itens;
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemPedidoRequest request : requests) {
            ItemPedido item = salvarItem(pedido, request);
            itens.add(item);
            subtotal = subtotal.add(item.getSubtotal());
        }
        atualizarTotais(pedido, subtotal);
        return itens;
    }

    private ItemPedido salvarItem(Pedido pedido, ItemPedidoRequest request) {
        BigDecimal quantidade = validator.validarQuantidade(request.getQuantidade());
        var produto = validator.validarProdutoAtivo(request.getProdutoId());

        ItemPedido item = mapper.toItemEntity(request, produto);
        item.setPedido(pedido);
        item.setQuantidade(quantidade);
        item.setPrecoUnitario(produto.getPrecoVenda());
        item.setDesconto(DESCONTO_ZERO);
        item.setSubtotal(calcularSubtotal(item));
        return repository.save(item);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ItemPedidoResponse atualizar(Integer id, ItemPedidoRequest request) {
        Pedido pedido = pedidoValidator.validarPedidoParaAtualizacao(validator.buscarPedidoIdDoItem(id));
        ItemPedido item = validator.validarItemPedido(id);
        validator.validarItemPertenceAoPedido(item, pedido.getId());
        pedidoValidator.validarPedidoEditavel(pedido);

        BigDecimal quantidade = validator.validarQuantidade(request.getQuantidade());
        var produto = validator.validarProdutoAtivo(request.getProdutoId());
        boolean trocouProduto = !produto.getId().equals(item.getProduto().getId());

        mapper.updateItemEntity(item, request, produto);
        item.setQuantidade(quantidade);
        if (trocouProduto) {
            item.setPrecoUnitario(produto.getPrecoVenda());
            item.setDesconto(DESCONTO_ZERO);
        }
        item.setSubtotal(calcularSubtotal(item));

        atualizarTotais(pedido);
        return mapper.toItemResponse(item);
    }

    private BigDecimal calcularSubtotal(ItemPedido item) {
        return validator.arredondarEValidarValor(item.getPrecoUnitario().multiply(item.getQuantidade()));
    }

    @Transactional(readOnly = true)
    public ItemPedidoResponse buscarPorId(Integer id) {
        return mapper.toItemResponse(validator.validarItemPedido(id));
    }

    @Transactional(readOnly = true)
    public List<ItemPedidoResumoResponse> listar(ItemPedidoFilter filter) {
        return repository.findAll(ItemPedidoSpecification.filtro(filter))
                .stream()
                .map(mapper::toItemResumoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ItemPedidoResumoResponse> listarPorPedido(Integer pedidoId) {
        pedidoValidator.validarPedido(pedidoId);

        return repository.findByPedidoId(pedidoId)
                .stream()
                .map(mapper::toItemResumoResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ItemPedidoResumoResponse> listar(ItemPedidoFilter filter, Pageable pageable) {
        return repository.findAll(ItemPedidoSpecification.filtro(filter), pageable)
                .map(mapper::toItemResumoResponse);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void remover(Integer id) {
        Pedido pedido = pedidoValidator.validarPedidoParaAtualizacao(validator.buscarPedidoIdDoItem(id));
        ItemPedido item = validator.validarItemPedido(id);
        validator.validarItemPertenceAoPedido(item, pedido.getId());
        pedidoValidator.validarPedidoEditavel(pedido);
        validator.validarItemSemBordas(id);

        repository.delete(item);
        atualizarTotais(pedido);
    }

    private void atualizarTotais(Pedido pedido) {
        repository.flush();
        atualizarTotais(pedido, zeroSeNulo(repository.somarSubtotais(pedido.getId())));
    }

    private void atualizarTotais(Pedido pedido, BigDecimal subtotal) {
        BigDecimal subtotalValidado = validator.arredondarEValidarValor(subtotal);
        BigDecimal total = validator.arredondarEValidarValor(
                subtotalValidado.subtract(zeroSeNulo(pedido.getDesconto())).add(zeroSeNulo(pedido.getTaxaEntrega())));
        pedido.setSubtotal(subtotalValidado);
        pedido.setTotal(total);
        pedido.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));
    }

    private static BigDecimal zeroSeNulo(BigDecimal valor) {
        return valor != null ? valor : BigDecimal.ZERO;
    }
}
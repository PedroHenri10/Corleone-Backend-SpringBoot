package com.corleone.pedido.validator;

import com.corleone.pedido.entity.ItemPedido;
import com.corleone.pedido.repository.ItemPedidoRepository;
import com.corleone.pedido.repository.PedidoBordaRepository;
import com.corleone.produto.entity.Produto;
import com.corleone.produto.repository.ProdutoRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
public class ItemPedidoValidator {

    private final ItemPedidoRepository repository;
    private final ProdutoRepository produtoRepository;
    private final PedidoBordaRepository pedidoBordaRepository;

    public ItemPedido validarItemPedido(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.ITEM_PEDIDO_NAO_ENCONTRADO));
    }

    public Integer buscarPedidoIdDoItem(Integer id) {
        return repository.buscarPedidoIdDoItem(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.ITEM_PEDIDO_NAO_ENCONTRADO));
    }

    public Produto validarProduto(Integer id) {
        return produtoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.PRODUTO_NAO_ENCONTRADO));
    }

    public Produto validarProdutoAtivo(Integer id) {
        Produto produto = validarProduto(id);
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BusinessException(ErrorEnum.PRODUTO_INATIVO);
        }
        return produto;
    }

    public void validarItemPertenceAoPedido(ItemPedido itemPedido, Integer pedidoId) {
        if (itemPedido.getPedido() == null || !itemPedido.getPedido().getId().equals(pedidoId)) {

            throw new BusinessException(ErrorEnum.ITEM_PEDIDO_INVALIDO);
        }
    }

    public BigDecimal validarQuantidade(BigDecimal quantidade) {
        if (quantidade == null || quantidade.signum() <= 0
                || (long) quantidade.precision() - quantidade.scale() > 7) {
            throw new BusinessException(ErrorEnum.QUANTIDADE_ITEM_PEDIDO_INVALIDA);
        }

        BigDecimal normalizada = quantidade.stripTrailingZeros();
        if (normalizada.scale() > 3) {
            throw new BusinessException(ErrorEnum.QUANTIDADE_ITEM_PEDIDO_INVALIDA);
        }
        return normalizada.setScale(3);
    }

    public BigDecimal arredondarEValidarValor(BigDecimal valor) {
        BigDecimal arredondado = valor.setScale(2, RoundingMode.HALF_UP);
        if (valor.signum() < 0 || arredondado.precision() > 10) {
            throw new BusinessException(ErrorEnum.ITEM_PEDIDO_INVALIDO);
        }
        return arredondado;
    }

    public void validarItemSemBordas(Integer id) {
        if (pedidoBordaRepository.existsByItemPedidoId(id)) {
            throw new BusinessException(ErrorEnum.ITEM_PEDIDO_INVALIDO);
        }
    }
}
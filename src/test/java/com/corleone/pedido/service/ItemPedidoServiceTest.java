package com.corleone.pedido.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pedido.dto.ItemPedidoRequest;
import com.corleone.pedido.entity.ItemPedido;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.ItemPedidoRepository;
import com.corleone.pedido.repository.PedidoBordaRepository;
import com.corleone.pedido.validator.ItemPedidoValidator;
import com.corleone.pedido.validator.PedidoValidator;
import com.corleone.produto.entity.Produto;
import com.corleone.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ItemPedidoServiceTest {

    private final ItemPedidoRepository repository = mock(ItemPedidoRepository.class);
    private final ProdutoRepository produtos = mock(ProdutoRepository.class);
    private final PedidoBordaRepository bordas = mock(PedidoBordaRepository.class);
    private final PedidoMapper mapper = mock(PedidoMapper.class);
    private final PedidoValidator pedidos = mock(PedidoValidator.class);
    private final ItemPedidoService service = new ItemPedidoService(repository, mapper,
            new ItemPedidoValidator(repository, produtos, bordas), pedidos);

    @Test
    void somaSubtotaisJaArredondadosNaCriacao() {
        Pedido pedido = Pedido.builder().id(1).build();
        Produto produto = produto(true);
        ItemPedidoRequest request = request("0.005");
        when(produtos.findById(2)).thenReturn(Optional.of(produto));
        when(mapper.toItemEntity(request, produto)).thenAnswer(inv -> new ItemPedido());
        when(repository.save(any(ItemPedido.class))).thenAnswer(inv -> inv.getArgument(0));

        List<ItemPedido> itens = service.criarItens(pedido, List.of(request, request));

        assertEquals(2, itens.size());
        assertTrue(itens.stream().allMatch(item -> new BigDecimal("0.01").equals(item.getSubtotal())));
        assertEquals(new BigDecimal("0.02"), pedido.getSubtotal());
        assertEquals(pedido.getSubtotal(), pedido.getTotal());
    }

    @Test
    void mantemPrecoDoItemQuandoPrecoDoCatalogoMuda() {
        Pedido pedido = Pedido.builder().id(1).build();
        Produto catalogo = produto(true);
        ItemPedido item = ItemPedido.builder().id(3).pedido(pedido).produto(catalogo)
                .precoUnitario(new BigDecimal("2.50")).build();
        when(repository.buscarPedidoIdDoItem(3)).thenReturn(Optional.of(1));
        when(pedidos.validarPedidoParaAtualizacao(1)).thenReturn(pedido);
        when(repository.findById(3)).thenReturn(Optional.of(item));
        when(produtos.findById(2)).thenReturn(Optional.of(catalogo));
        when(repository.somarSubtotais(1)).thenAnswer(inv -> item.getSubtotal());

        service.atualizar(3, request("2"));

        assertEquals(new BigDecimal("2.50"), item.getPrecoUnitario());
        assertEquals(new BigDecimal("5.00"), item.getSubtotal());
        assertEquals(item.getSubtotal(), pedido.getTotal());
        var ordem = inOrder(repository, pedidos);
        ordem.verify(repository).buscarPedidoIdDoItem(3);
        ordem.verify(pedidos).validarPedidoParaAtualizacao(1);
        ordem.verify(repository).findById(3);
        ordem.verify(repository).flush();
        ordem.verify(repository).somarSubtotais(1);
    }

    @Test
    void rejeitaProdutoInativoAntesDeGravarItem() {
        Pedido pedido = Pedido.builder().id(1).build();
        when(pedidos.validarPedidoParaAtualizacao(1)).thenReturn(pedido);
        when(produtos.findById(2)).thenReturn(Optional.of(produto(false)));

        BusinessException erro = assertThrows(BusinessException.class, () -> service.criar(1, request("1")));

        assertEquals(ErrorEnum.PRODUTO_INATIVO, erro.getErrorEnum());
        verify(repository, never()).save(any(ItemPedido.class));
    }

    @Test
    void naoRemoveItemComBorda() {
        Pedido pedido = Pedido.builder().id(1).build();
        when(repository.buscarPedidoIdDoItem(3)).thenReturn(Optional.of(1));
        when(pedidos.validarPedidoParaAtualizacao(1)).thenReturn(pedido);
        when(repository.findById(3)).thenReturn(Optional.of(ItemPedido.builder().pedido(pedido).build()));
        when(bordas.existsByItemPedidoId(3)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service.remover(3));

        verify(repository, never()).delete(any(ItemPedido.class));
    }

    private Produto produto(boolean ativo) {
        return Produto.builder().id(2).ativo(ativo).precoVenda(new BigDecimal("1.00")).build();
    }

    private ItemPedidoRequest request(String quantidade) {
        return ItemPedidoRequest.builder().produtoId(2).quantidade(new BigDecimal(quantidade)).build();
    }
}

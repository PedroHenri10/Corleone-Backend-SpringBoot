package com.corleone.pedido.mapper;

import com.corleone.pedido.dto.*;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.entity.ItemPedido;
import com.corleone.cliente.entity.Cliente;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.mesa.entity.Mesa;
import com.corleone.cupom.entity.Cupom;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.produto.entity.Produto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PedidoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", source = "cliente")
    @Mapping(target = "funcionario", source = "funcionario")
    @Mapping(target = "mesa", source = "mesa")
    @Mapping(target = "cupom", source = "cupom")
    @Mapping(target = "pagamento", source = "pagamento")
    @Mapping(target = "tipo", source = "request.tipo")
    @Mapping(target = "observacao", source = "request.observacao")
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "desconto", ignore = true)
    @Mapping(target = "taxaEntrega", ignore = true)
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "itens", ignore = true)
    @Mapping(target = "historicos", ignore = true)
    Pedido toEntity(PedidoRequest request, Cliente cliente, Funcionario funcionario, Mesa mesa, Cupom cupom, Pagamento pagamento);

    @Mapping(target = "clienteId", source = "cliente.id")
    @Mapping(target = "cliente", source = "cliente.nome")
    @Mapping(target = "funcionarioId", source = "funcionario.funId")
    @Mapping(target = "funcionario", source = "funcionario.funNome")
    @Mapping(target = "mesaId", source = "mesa.id")
    @Mapping(target = "mesa", source = "mesa.numero")
    @Mapping(target = "cupomId", source = "cupom.id")
    @Mapping(target = "cupom", source = "cupom.codigo")
    @Mapping(target = "pagamentoId", source = "pagamento.id")
    @Mapping(target = "pagamento", source = "pagamento.nome")
    @Mapping(target = "itens", source = "itens")
    PedidoResponse toResponse(Pedido pedido);

    @Mapping(target = "cliente", source = "cliente.nome")
    @Mapping(target = "funcionario", source = "funcionario.funNome")
    PedidoResumoResponse toResumoResponse(Pedido pedido);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", source = "cliente")
    @Mapping(target = "funcionario", source = "funcionario")
    @Mapping(target = "mesa", source = "mesa")
    @Mapping(target = "cupom", source = "cupom")
    @Mapping(target = "pagamento", source = "pagamento")
    @Mapping(target = "tipo", source = "request.tipo")
    @Mapping(target = "observacao", source = "request.observacao")
    @Mapping(target = "subtotal", ignore = true)
    @Mapping(target = "desconto", ignore = true)
    @Mapping(target = "taxaEntrega", ignore = true)
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataCriacao", ignore = true)
    @Mapping(target = "dataAtualizacao", ignore = true)
    @Mapping(target = "itens", ignore = true)
    @Mapping(target = "historicos", ignore = true)
    void updateEntity(@MappingTarget Pedido pedido, PedidoRequest request, Cliente cliente, Funcionario funcionario, Mesa mesa, Cupom cupom, Pagamento pagamento);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pedido", ignore = true)
    @Mapping(target = "produto", source = "produto")
    @Mapping(target = "quantidade", source = "request.quantidade")
    @Mapping(target = "observacao", source = "request.observacao")
    @Mapping(target = "precoUnitario", ignore = true)
    @Mapping(target = "desconto", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    ItemPedido toItemEntity(ItemPedidoRequest request, Produto produto);

    @Mapping(target = "pedidoId", source = "pedido.id")
    @Mapping(target = "produtoId", source = "produto.id")
    @Mapping(target = "produto", source = "produto.nome")
    ItemPedidoResponse toItemResponse(ItemPedido itemPedido);

    @Mapping(target = "produto", source = "produto.nome")
    ItemPedidoResumoResponse toItemResumoResponse(ItemPedido itemPedido);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "pedido", ignore = true)
    @Mapping(target = "produto", source = "produto")
    @Mapping(target = "quantidade", source = "request.quantidade")
    @Mapping(target = "observacao", source = "request.observacao")
    @Mapping(target = "precoUnitario", ignore = true)
    @Mapping(target = "desconto", ignore = true)
    @Mapping(target = "subtotal", ignore = true)
    void updateItemEntity(@MappingTarget ItemPedido itemPedido, ItemPedidoRequest request, Produto produto);
}
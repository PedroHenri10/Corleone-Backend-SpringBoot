package com.corleone.pedido.repository;

import com.corleone.pedido.entity.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Integer>, JpaSpecificationExecutor<ItemPedido> {

    List<ItemPedido> findByPedidoId(Integer pedidoId);

    @Query("select i.pedido.id from ItemPedido i where i.id = :id")
    Optional<Integer> buscarPedidoIdDoItem(@Param("id") Integer id);

    @Query("select sum(i.subtotal) from ItemPedido i where i.pedido.id = :pedidoId")
    BigDecimal somarSubtotais(@Param("pedidoId") Integer pedidoId);
}
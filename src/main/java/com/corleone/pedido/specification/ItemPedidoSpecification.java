package com.corleone.pedido.specification;

import com.corleone.pedido.dto.ItemPedidoFilter;
import com.corleone.pedido.entity.ItemPedido;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ItemPedidoSpecification {

    private ItemPedidoSpecification() {
    }

    public static Specification<ItemPedido> filtro(ItemPedidoFilter filter) {
        ItemPedidoFilter filtro = filter == null ? new ItemPedidoFilter() : filter;
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getPedidoId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("pedido").get("id"),
                                filtro.getPedidoId()
                        )
                );
            }

            if (filtro.getProdutoId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("produto").get("id"),
                                filtro.getProdutoId()
                        )
                );
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
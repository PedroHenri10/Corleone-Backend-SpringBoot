package com.corleone.pedido.specification;

import com.corleone.pedido.dto.HistoricoPedidoFilter;
import com.corleone.pedido.entity.HistoricoPedido;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HistoricoPedidoSpecification {

    private HistoricoPedidoSpecification() {
    }

    public static Specification<HistoricoPedido> filtro(HistoricoPedidoFilter filter) {
        HistoricoPedidoFilter filtro = filter == null ? new HistoricoPedidoFilter() : filter;
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getPedidoId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("pedido").get("id"), filtro.getPedidoId()));
            }

            if (filtro.getFuncionarioId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("funcionario").get("funId"), filtro.getFuncionarioId()));
            }

            if (filtro.getStatusAnterior() != null && !filtro.getStatusAnterior().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("statusAnterior"), filtro.getStatusAnterior()));
            }

            if (filtro.getStatusNovo() != null && !filtro.getStatusNovo().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("statusNovo"), filtro.getStatusNovo()));
            }

            if (filtro.getDataInicial() != null) {
                LocalDateTime dataInicial = filtro.getDataInicial().atStartOfDay();
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("data"), dataInicial));
            }

            if (filtro.getDataFinal() != null) {
                LocalDateTime dataFinal = filtro.getDataFinal().atTime(LocalTime.MAX);
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("data"), dataFinal));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
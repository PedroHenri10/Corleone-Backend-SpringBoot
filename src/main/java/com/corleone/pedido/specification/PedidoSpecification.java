package com.corleone.pedido.specification;

import com.corleone.pedido.dto.PedidoFilter;
import com.corleone.pedido.entity.Pedido;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class PedidoSpecification {

    private PedidoSpecification() {
    }

    public static Specification<Pedido> filtro(PedidoFilter filter) {
        PedidoFilter filtro = filter == null ? new PedidoFilter() : filter;
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getClienteId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("cliente").get("id"),
                                filtro.getClienteId()
                        )
                );
            }

            if (filtro.getFuncionarioId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("funcionario").get("funId"),
                                filtro.getFuncionarioId()
                        )
                );
            }

            if (filtro.getMesaId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("mesa").get("id"),
                                filtro.getMesaId()
                        )
                );
            }

            if (filtro.getTipo() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("tipo"),
                                filtro.getTipo()
                        )
                );
            }

            if (filtro.getStatus() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("status"),
                                filtro.getStatus()
                        )
                );
            }

            if (filtro.getDataInicial() != null) {
                LocalDateTime dataInicial =
                        filtro.getDataInicial().atStartOfDay();

                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("dataCriacao"),
                                dataInicial
                        )
                );
            }

            if (filtro.getDataFinal() != null) {
                LocalDateTime dataFinal =
                        filtro.getDataFinal().atTime(LocalTime.MAX);

                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("dataCriacao"),
                                dataFinal
                        )
                );
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
package com.corleone.estoque.specification;

import com.corleone.estoque.dto.EstoqueFilter;
import com.corleone.estoque.entity.Estoque;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class EstoqueSpecification {

    private EstoqueSpecification() {
    }

    public static Specification<Estoque> filtrar(EstoqueFilter filter) {
        EstoqueFilter filtro = filter == null ? new EstoqueFilter() : filter;

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getProdutoId() != null) {
                predicates.add(builder.equal(root.get("produto").get("id"), filtro.getProdutoId()));
            }

            if (filtro.getFuncionarioId() != null) {
                predicates.add(builder.equal(root.get("funcionario").get("funId"), filtro.getFuncionarioId()));
            }

            if (filtro.getTipo() != null) {
                predicates.add(builder.equal(root.get("tipo"), filtro.getTipo()));
            }

            if (filtro.getDocumento() != null && !filtro.getDocumento().isBlank()) {
                predicates.add(builder.like(
                        builder.lower(root.get("documento")),
                        "%" + filtro.getDocumento().toLowerCase() + "%"
                ));
            }

            if (filtro.getDataInicial() != null) {
                predicates.add(builder.greaterThanOrEqualTo(
                        root.get("dataMovimentacao"),
                        filtro.getDataInicial()
                ));
            }

            if (filtro.getDataFinal() != null) {
                predicates.add(builder.lessThanOrEqualTo(
                        root.get("dataMovimentacao"),
                        filtro.getDataFinal()
                ));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

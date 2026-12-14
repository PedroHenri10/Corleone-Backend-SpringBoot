package com.corleone.estoque.specification;

import com.corleone.estoque.dto.MovimentoIngredienteFilter;
import com.corleone.estoque.entity.MovimentoIngrediente;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MovimentoIngredienteSpecification {

    private MovimentoIngredienteSpecification() {
    }

    public static Specification<MovimentoIngrediente> filtrar(MovimentoIngredienteFilter filter) {
        MovimentoIngredienteFilter filtro = filter == null ? new MovimentoIngredienteFilter() : filter;

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getIngredienteId() != null) {
                predicates.add(builder.equal(
                        root.get("ingrediente").get("id"),
                        filtro.getIngredienteId()));
            }

            if (filtro.getFuncionarioId() != null) {
                predicates.add(builder.equal(
                        root.get("funcionario").get("funId"),
                        filtro.getFuncionarioId()));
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
                        filtro.getDataInicial()));
            }

            if (filtro.getDataFinal() != null) {
                predicates.add(builder.lessThanOrEqualTo(
                        root.get("dataMovimentacao"),
                        filtro.getDataFinal()));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

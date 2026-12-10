package com.corleone.tamanho.specification;

import com.corleone.tamanho.dto.TamanhoFiltro;
import com.corleone.tamanho.entity.Tamanho;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class TamanhoSpecification {

    private TamanhoSpecification() {
    }

    public static Specification<Tamanho> filtrar(TamanhoFiltro filtro) {
        TamanhoFiltro filter = filtro == null ? new TamanhoFiltro() : filtro;
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (Boolean.FALSE.equals(filter.getAtivo())) {
                predicates.add(builder.isFalse(root.get("ativo")));
            } else {
                predicates.add(builder.isTrue(root.get("ativo")));
            }
            if (filter.getNome() != null && !filter.getNome().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("nome")),
                        "%" + filter.getNome().trim().toLowerCase() + "%"));
            }
            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

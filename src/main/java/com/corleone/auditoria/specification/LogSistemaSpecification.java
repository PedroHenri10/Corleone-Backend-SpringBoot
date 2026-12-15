package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.entity.LogSistema;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class LogSistemaSpecification {

    private LogSistemaSpecification() {
    }

    public static Specification<LogSistema> filtrar(LogSistemaFilter filtro) {
        LogSistemaFilter filter = filtro == null ? new LogSistemaFilter() : filtro;

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getUsuarioId() != null) {
                predicates.add(builder.equal(root.get("usuario").get("id"), filter.getUsuarioId()));
            }
            if (filter.getAcao() != null) {
                predicates.add(builder.equal(root.get("acao"), filter.getAcao()));
            }
            if (filter.getTabela() != null && !filter.getTabela().isBlank()) {
                predicates.add(builder.equal(builder.lower(root.get("tabela")), filter.getTabela().trim().toLowerCase()));
            }
            if (filter.getRegistroId() != null) {
                predicates.add(builder.equal(root.get("registroId"), filter.getRegistroId()));
            }
            if (filter.getDataInicial() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("data"), filter.getDataInicial()));
            }
            if (filter.getDataFinal() != null) {
                predicates.add(builder.lessThan(root.get("data"), filter.getDataFinal()));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

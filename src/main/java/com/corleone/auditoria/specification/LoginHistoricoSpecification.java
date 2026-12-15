package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.entity.LoginHistorico;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class LoginHistoricoSpecification {

    private LoginHistoricoSpecification() {
    }

    public static Specification<LoginHistorico> filtrar(LoginHistoricoFilter filtro) {
        LoginHistoricoFilter filter = filtro == null ? new LoginHistoricoFilter() : filtro;

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getUsuarioId() != null) {
                predicates.add(builder.equal(root.get("usuario").get("id"), filter.getUsuarioId()));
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

package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.entity.SessaoUsuario;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class SessaoUsuarioSpecification {

    private SessaoUsuarioSpecification() {
    }

    public static Specification<SessaoUsuario> filtrar(SessaoUsuarioFilter filtro) {
        SessaoUsuarioFilter filter = filtro == null ? new SessaoUsuarioFilter() : filtro;

        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getUsuarioId() != null) {
                predicates.add(builder.equal(root.get("usuario").get("id"), filter.getUsuarioId()));
            }
            if (filter.getAtiva() != null) {
                predicates.add(builder.equal(root.get("ativa"), filter.getAtiva()));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

package com.corleone.mesa.specification;

import com.corleone.mesa.dto.MesaFilter;
import com.corleone.mesa.entity.Mesa;
import com.corleone.shared.enums.StatusMesa;
import org.springframework.data.jpa.domain.Specification;

public final class MesaSpecification {

    private MesaSpecification() {
    }

    public static Specification<Mesa> filtro(MesaFilter filter) {
        MesaFilter filtro = filter == null ? new MesaFilter() : filter;

        return Specification.where(numero(filtro.getNumero()))
                .and(capacidade(filtro.getCapacidade()))
                .and(status(filtro.getStatus()))
                .and(ativo(filtro.getAtivo()));
    }

    private static Specification<Mesa> numero(Integer numero) {
        return (root, query, cb) -> numero == null
                ? null
                : cb.equal(root.get("numero"), numero);
    }

    private static Specification<Mesa> capacidade(Integer capacidade) {
        return (root, query, cb) -> capacidade == null
                ? null
                : cb.equal(root.get("capacidade"), capacidade);
    }

    private static Specification<Mesa> status(StatusMesa status) {
        return (root, query, cb) -> status == null
                ? null
                : cb.equal(root.get("status"), status);
    }

    /**
     * ativo ausente ou true: somente registros ativos.
     * ativo false: somente registros inativos.
     */
    private static Specification<Mesa> ativo(Boolean ativo) {
        if (Boolean.FALSE.equals(ativo)) {
            return (root, query, cb) -> cb.equal(root.get("ativo"), false);
        }

        return (root, query, cb) -> cb.isTrue(root.get("ativo"));
    }
}

package com.corleone.pagamento.specification;

import com.corleone.pagamento.dto.PagamentoFilter;
import com.corleone.pagamento.entity.Pagamento;
import org.springframework.data.jpa.domain.Specification;

public final class PagamentoSpecification {

    private PagamentoSpecification() {
    }

    public static Specification<Pagamento> filtro(PagamentoFilter filter) {
        PagamentoFilter filtro = filter == null ? new PagamentoFilter() : filter;

        return Specification.where(nome(filtro.getNome()))
                .and(ativo(filtro.getAtivo()));
    }

    private static Specification<Pagamento> nome(String nome) {
        return (root, query, cb) ->
                nome == null || nome.isBlank()
                        ? null
                        : cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%");
    }

    /**
     * ativo ausente ou true: somente registros ativos.
     * ativo false: somente registros inativos.
     */
    private static Specification<Pagamento> ativo(Boolean ativo) {
        if (Boolean.FALSE.equals(ativo)) {
            return (root, query, cb) -> cb.equal(root.get("ativo"), false);
        }

        return (root, query, cb) -> cb.isTrue(root.get("ativo"));
    }
}

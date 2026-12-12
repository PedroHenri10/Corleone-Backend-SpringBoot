package com.corleone.promocao.specification;

import com.corleone.promocao.dto.PromocaoFilter;
import com.corleone.promocao.entity.Promocao;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public final class PromocaoSpecification {

    private PromocaoSpecification() {
    }

    public static Specification<Promocao> produtoId(Integer produtoId) {
        return (root, query, cb) ->
                produtoId == null ? null : cb.equal(root.get("produto").get("id"), produtoId);
    }

    public static Specification<Promocao> nome(String nome) {
        return (root, query, cb) ->
                nome == null || nome.isBlank() ? null : cb.like(cb.lower(root.get("nome")),
                        "%" + nome.trim().toLowerCase() + "%");
    }

    public static Specification<Promocao> ativa(Boolean ativa) {
        return (root, query, cb) ->
                ativa == null ? null : Boolean.FALSE.equals(ativa)
                        ? cb.isFalse(root.get("ativa"))
                        : cb.isTrue(root.get("ativa"));
    }

    public static Specification<Promocao> dataInicio(LocalDateTime dataInicio) {

        return (root, query, cb) ->
                dataInicio == null ? null : cb.greaterThanOrEqualTo(root.get("dataInicio"), dataInicio);
    }

    public static Specification<Promocao> dataFim(
            LocalDateTime dataFim) {

        return (root, query, cb) ->
                dataFim == null ? null : cb.lessThanOrEqualTo(root.get("dataFim"), dataFim);
    }

    public static Specification<Promocao> somenteAtivas() {
        return (root, query, cb) ->
                cb.isTrue(root.get("ativa"));
    }

    public static Specification<Promocao> emVigencia(LocalDateTime agora) {

        return (root, query, cb) ->
                cb.and(cb.isTrue(root.get("ativa")), cb.lessThanOrEqualTo(root.get("dataInicio"), agora),
                        cb.greaterThanOrEqualTo(root.get("dataFim"), agora));
    }

    public static Specification<Promocao> filtro(PromocaoFilter filter) {

        PromocaoFilter filtro = filter == null ? new PromocaoFilter() : filter;
        Specification<Promocao> specification = Specification.where(produtoId(filtro.getProdutoId()))
                .and(nome(filtro.getNome()))
                .and(ativa(filtro.getAtiva() == null ? true : filtro.getAtiva()))
                .and(dataInicio(filtro.getDataInicio()))
                .and(dataFim(filtro.getDataFim()));
        return specification;
    }
}
package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.entity.LoginHistorico;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginHistoricoSpecificationTest {

    @Test
    void filtroNuloNaoAdicionaPredicados() {
        Consulta<LoginHistorico> consulta = consulta();

        executar(LoginHistoricoSpecification.filtrar(null), consulta);

        assertEquals(0, consulta.quantidade);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filtraUsuarioEIntervaloComFimExclusivo() {
        Consulta<LoginHistorico> consulta = consulta();
        Path<Object> usuario = mock(Path.class);
        Path<Object> usuarioId = mock(Path.class);
        Path<LocalDateTime> data = mock(Path.class);
        when(consulta.root.get("usuario")).thenReturn(usuario);
        when(usuario.get("id")).thenReturn(usuarioId);
        when(consulta.root.<LocalDateTime>get("data")).thenReturn(data);
        LocalDateTime inicio = LocalDateTime.of(2026, 3, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 4, 1, 0, 0);
        LoginHistoricoFilter filtro = new LoginHistoricoFilter();
        filtro.setUsuarioId(4);
        filtro.setDataInicial(inicio);
        filtro.setDataFinal(fim);

        executar(LoginHistoricoSpecification.filtrar(filtro), consulta);

        assertEquals(3, consulta.quantidade);
        verify(consulta.builder).equal(usuarioId, 4);
        verify(consulta.builder).greaterThanOrEqualTo(data, inicio);
        verify(consulta.builder).lessThan(data, fim);
    }

    @SuppressWarnings("unchecked")
    private static void executar(Specification<LoginHistorico> specification, Consulta<LoginHistorico> consulta) {
        specification.toPredicate(consulta.root, mock(CriteriaQuery.class), consulta.builder);
    }

    @SuppressWarnings("unchecked")
    private static Consulta<LoginHistorico> consulta() {
        Consulta<LoginHistorico> consulta = new Consulta<>();
        consulta.root = mock(jakarta.persistence.criteria.Root.class);
        consulta.builder = mock(CriteriaBuilder.class);
        when(consulta.builder.and(any(Predicate[].class))).thenAnswer(invocacao -> {
            consulta.quantidade = invocacao.getArguments().length;
            return mock(Predicate.class);
        });
        return consulta;
    }

    private static final class Consulta<T> {
        private jakarta.persistence.criteria.Root<T> root;
        private CriteriaBuilder builder;
        private int quantidade = -1;
    }
}

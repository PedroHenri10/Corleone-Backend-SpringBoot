package com.corleone.auditoria.specification;

import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.entity.LogSistema;
import com.corleone.shared.enums.AcaoLog;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LogSistemaSpecificationTest {

    @Test
    void filtroNuloNaoAdicionaPredicados() {
        RootDupla<LogSistema> consulta = consulta();

        executar(LogSistemaSpecification.filtrar(null), consulta);

        assertEquals(0, consulta.quantidade);
        verify(consulta.root, never()).get(any(String.class));
    }

    @Test
    void tabelaEmBrancoEIgnoradaEDemaisFiltrosEntramNaConsulta() {
        RootDupla<LogSistema> consulta = consulta();
        LogSistemaFilter filtro = new LogSistemaFilter();
        filtro.setTabela("   ");

        executar(LogSistemaSpecification.filtrar(filtro), consulta);

        assertEquals(0, consulta.quantidade);
        verify(consulta.builder, never()).lower(any());
    }

    @Test
    @SuppressWarnings("unchecked")
    void combinaUsuarioAcaoTabelaRegistroEIntervaloComFimExclusivo() {
        RootDupla<LogSistema> consulta = consulta();
        Path<Object> usuario = mock(Path.class);
        Path<Object> usuarioId = mock(Path.class);
        Path<AcaoLog> acao = mock(Path.class);
        Path<String> tabela = mock(Path.class);
        Path<Object> registroId = mock(Path.class);
        Path<LocalDateTime> data = mock(Path.class);
        Expression<String> tabelaMinuscula = mock(Expression.class);
        when(consulta.root.get("usuario")).thenReturn(usuario);
        when(usuario.get("id")).thenReturn(usuarioId);
        when(consulta.root.<AcaoLog>get("acao")).thenReturn(acao);
        when(consulta.root.<String>get("tabela")).thenReturn(tabela);
        when(consulta.builder.lower(tabela)).thenReturn(tabelaMinuscula);
        when(consulta.root.get("registroId")).thenReturn(registroId);
        when(consulta.root.<LocalDateTime>get("data")).thenReturn(data);

        LocalDateTime inicio = LocalDateTime.of(2026, 3, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 4, 1, 0, 0);
        LogSistemaFilter filtro = new LogSistemaFilter();
        filtro.setUsuarioId(4);
        filtro.setAcao(AcaoLog.UPDATE);
        filtro.setTabela("  MeSa  ");
        filtro.setRegistroId(10);
        filtro.setDataInicial(inicio);
        filtro.setDataFinal(fim);

        executar(LogSistemaSpecification.filtrar(filtro), consulta);

        assertEquals(6, consulta.quantidade);
        verify(consulta.builder).equal(usuarioId, 4);
        verify(consulta.builder).equal(acao, AcaoLog.UPDATE);
        verify(consulta.builder).equal(tabelaMinuscula, "mesa");
        verify(consulta.builder).equal(registroId, 10);
        verify(consulta.builder).greaterThanOrEqualTo(data, inicio);
        verify(consulta.builder).lessThan(data, fim);
    }

    @SuppressWarnings("unchecked")
    private static void executar(Specification<LogSistema> specification, RootDupla<LogSistema> consulta) {
        specification.toPredicate(consulta.root, mock(CriteriaQuery.class), consulta.builder);
    }

    @SuppressWarnings("unchecked")
    private static RootDupla<LogSistema> consulta() {
        RootDupla<LogSistema> consulta = new RootDupla<>();
        consulta.root = mock(jakarta.persistence.criteria.Root.class);
        consulta.builder = mock(CriteriaBuilder.class);
        when(consulta.builder.and(any(Predicate[].class))).thenAnswer(invocacao -> {
            consulta.quantidade = invocacao.getArguments().length;
            return mock(Predicate.class);
        });
        return consulta;
    }

    private static final class RootDupla<T> {
        private jakarta.persistence.criteria.Root<T> root;
        private CriteriaBuilder builder;
        private int quantidade = -1;
    }
}

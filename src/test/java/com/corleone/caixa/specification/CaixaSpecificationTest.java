package com.corleone.caixa.specification;

import com.corleone.caixa.dto.CaixaFilter;
import com.corleone.caixa.entity.Caixa;
import com.corleone.shared.enums.StatusCaixa;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class CaixaSpecificationTest {

    @Test
    void filtrosAusentesNaoCriamPredicado() {
        assertNull(CaixaSpecification.funcionarioId(null).toPredicate(null, null, null));
        assertNull(CaixaSpecification.status(null).toPredicate(null, null, null));
        assertNull(CaixaSpecification.dataInicial(null).toPredicate(null, null, null));
        assertNull(CaixaSpecification.dataFinal(null).toPredicate(null, null, null));
        assertNull(CaixaSpecification.filtro(null));
        assertNull(CaixaSpecification.filtro(new CaixaFilter()).toPredicate(null, null, null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void periodoAbreNoInicioDoDiaEFechaAntesDoDiaSeguinte() {
        Root<Caixa> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<LocalDateTime> data = mock(Path.class);
        doReturn(data).when(root).get("dataAbertura");
        LocalDate inicio = LocalDate.of(2026, 9, 1);
        LocalDate fim = LocalDate.of(2026, 9, 30);

        CaixaSpecification.dataInicial(inicio).toPredicate(root, mock(CriteriaQuery.class), builder);
        CaixaSpecification.dataFinal(fim).toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).greaterThanOrEqualTo(data, inicio.atStartOfDay());
        verify(builder).lessThan(data, LocalDateTime.of(2026, 10, 1, 0, 0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filtroCombinaFuncionarioEStatusEAbertosUsaSomenteAberto() {
        Root<Caixa> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<Object> funcionario = mock(Path.class);
        Path<Object> funId = mock(Path.class);
        Path<Object> status = mock(Path.class);
        doReturn(funcionario).when(root).get("funcionario");
        doReturn(funId).when(funcionario).get("funId");
        doReturn(status).when(root).get("status");

        CaixaSpecification.filtro(CaixaFilter.builder().funcionarioId(10).status(StatusCaixa.FECHADO).build())
                .toPredicate(root, mock(CriteriaQuery.class), builder);
        CaixaSpecification.somenteAbertos().toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).equal(funId, 10);
        verify(builder).equal(status, StatusCaixa.FECHADO);
        verify(builder).equal(status, StatusCaixa.ABERTO);
    }
}

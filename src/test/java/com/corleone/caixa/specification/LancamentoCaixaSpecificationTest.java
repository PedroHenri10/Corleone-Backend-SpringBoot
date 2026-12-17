package com.corleone.caixa.specification;

import com.corleone.caixa.dto.LancamentoCaixaFilter;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.shared.enums.TipoLancamentoCaixa;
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

class LancamentoCaixaSpecificationTest {

    @Test
    void filtrosAusentesNaoCriamPredicado() {
        assertNull(LancamentoCaixaSpecification.caixaId(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.funcionarioId(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.pedidoId(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.pagamentoId(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.tipo(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.dataInicial(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.dataFinal(null).toPredicate(null, null, null));
        assertNull(LancamentoCaixaSpecification.filtro(null));
        assertNull(LancamentoCaixaSpecification.filtro(new LancamentoCaixaFilter()).toPredicate(null, null, null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void periodoUsaADataDoLancamentoAteODiaSeguinte() {
        Root<LancamentoCaixa> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<LocalDateTime> data = mock(Path.class);
        doReturn(data).when(root).get("data");

        LancamentoCaixaSpecification.dataFinal(LocalDate.of(2026, 9, 30))
                .toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).lessThan(data, LocalDateTime.of(2026, 10, 1, 0, 0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filtroCombinaCaixaPedidoPagamentoETipo() {
        Root<LancamentoCaixa> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<Object> caixa = mock(Path.class);
        Path<Object> caixaId = mock(Path.class);
        Path<Object> pedido = mock(Path.class);
        Path<Object> pedidoId = mock(Path.class);
        Path<Object> pagamento = mock(Path.class);
        Path<Object> pagamentoId = mock(Path.class);
        Path<Object> tipo = mock(Path.class);
        doReturn(caixa).when(root).get("caixa");
        doReturn(caixaId).when(caixa).get("id");
        doReturn(pedido).when(root).get("pedido");
        doReturn(pedidoId).when(pedido).get("id");
        doReturn(pagamento).when(root).get("pagamento");
        doReturn(pagamentoId).when(pagamento).get("id");
        doReturn(tipo).when(root).get("tipo");

        LancamentoCaixaSpecification.filtro(LancamentoCaixaFilter.builder()
                        .caixaId(1).pedidoId(25).pagamentoId(2).tipo(TipoLancamentoCaixa.ENTRADA).build())
                .toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).equal(caixaId, 1);
        verify(builder).equal(pedidoId, 25);
        verify(builder).equal(pagamentoId, 2);
        verify(builder).equal(tipo, TipoLancamentoCaixa.ENTRADA);
    }
}

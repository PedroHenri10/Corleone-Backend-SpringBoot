package com.corleone.avaliacao.specification;

import com.corleone.avaliacao.dto.AvaliacaoFilter;
import com.corleone.avaliacao.entity.Avaliacao;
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

class AvaliacaoSpecificationTest {

    @Test
    void filtrosAusentesNaoCriamPredicado() {
        assertNull(AvaliacaoSpecification.cliente(null).toPredicate(null, null, null));
        assertNull(AvaliacaoSpecification.pedido(null).toPredicate(null, null, null));
        assertNull(AvaliacaoSpecification.nota(null).toPredicate(null, null, null));
        assertNull(AvaliacaoSpecification.dataInicial(null).toPredicate(null, null, null));
        assertNull(AvaliacaoSpecification.dataFinal(null).toPredicate(null, null, null));
        assertNull(AvaliacaoSpecification.filtro(new AvaliacaoFilter()).toPredicate(null, null, null));
    }

    @Test
    @SuppressWarnings("unchecked")
    void intervaloIncluiOInicioDoPrimeiroDiaEOFimDoUltimo() {
        Root<Avaliacao> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<LocalDateTime> data = mock(Path.class);
        doReturn(data).when(root).get("dataCriacao");
        LocalDate inicio = LocalDate.of(2026, 8, 1);
        LocalDate fim = LocalDate.of(2026, 8, 31);

        AvaliacaoSpecification.dataInicial(inicio).toPredicate(root, mock(CriteriaQuery.class), builder);
        AvaliacaoSpecification.dataFinal(fim).toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).greaterThanOrEqualTo(data, inicio.atStartOfDay());
        verify(builder).lessThanOrEqualTo(data, LocalDateTime.of(2026, 8, 31, 23, 59, 59));
    }

    @Test
    @SuppressWarnings("unchecked")
    void filtroCombinaClientePedidoENota() {
        Root<Avaliacao> root = mock(Root.class);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        Path<Object> cliente = mock(Path.class);
        Path<Object> clienteId = mock(Path.class);
        Path<Object> pedido = mock(Path.class);
        Path<Object> pedidoId = mock(Path.class);
        Path<Object> nota = mock(Path.class);
        doReturn(cliente).when(root).get("cliente");
        doReturn(clienteId).when(cliente).get("id");
        doReturn(pedido).when(root).get("pedido");
        doReturn(pedidoId).when(pedido).get("id");
        doReturn(nota).when(root).get("nota");
        AvaliacaoFilter filtro = AvaliacaoFilter.builder().clienteId(5).pedidoId(10).nota(4).build();

        AvaliacaoSpecification.filtro(filtro).toPredicate(root, mock(CriteriaQuery.class), builder);

        verify(builder).equal(clienteId, 5);
        verify(builder).equal(pedidoId, 10);
        verify(builder).equal(nota, 4);
    }
}

package com.corleone.dashboard.service;

import com.corleone.dashboard.dto.AgrupamentoPeriodo;
import com.corleone.dashboard.dto.DashboardAdministrativoResponse;
import com.corleone.dashboard.dto.DashboardPeriodoFilter;
import com.corleone.dashboard.dto.DashboardOperacionalResponse;
import com.corleone.dashboard.repository.DashboardRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.enums.StatusCaixa;
import com.corleone.shared.enums.StatusEntrega;
import com.corleone.shared.enums.StatusMesa;
import com.corleone.shared.enums.StatusPedido;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock DashboardRepository repository;
    @InjectMocks DashboardService service;

    @Test
    void operacionalSomaPedidosEmAndamentoEConsultaOsIndicadores() {
        when(repository.countByStatus(StatusPedido.ABERTO)).thenReturn(2L);
        when(repository.countByStatus(StatusPedido.EM_PREPARO)).thenReturn(3L);
        when(repository.countByStatus(StatusPedido.PRONTO)).thenReturn(4L);
        when(repository.countByStatus(StatusPedido.EM_ENTREGA)).thenReturn(5L);
        when(repository.contarEntregasPorStatus(StatusEntrega.AGUARDANDO)).thenReturn(6L);
        when(repository.contarEntregasPorStatus(StatusEntrega.SAIU)).thenReturn(7L);
        when(repository.contarMesasAtivasPorStatus(StatusMesa.LIVRE)).thenReturn(8L);
        when(repository.contarMesasAtivasPorStatus(StatusMesa.OCUPADA)).thenReturn(9L);
        when(repository.contarMesasAtivasPorStatus(StatusMesa.RESERVADA)).thenReturn(10L);
        when(repository.contarCaixasPorStatus(StatusCaixa.ABERTO)).thenReturn(1L);

        DashboardOperacionalResponse resposta = service.operacional();

        assertEquals(2L, resposta.getPedidosAguardandoPreparo());
        assertEquals(3L, resposta.getPedidosEmPreparo());
        assertEquals(4L, resposta.getPedidosProntos());
        assertEquals(14L, resposta.getPedidosEmAndamento());
        assertEquals(6L, resposta.getEntregasPendentes());
        assertEquals(7L, resposta.getEntregasEmAndamento());
        assertEquals(8L, resposta.getMesasLivres());
        assertEquals(9L, resposta.getMesasOcupadas());
        assertEquals(10L, resposta.getMesasReservadas());
        assertEquals(1L, resposta.getCaixasAbertos());
    }

    @Test
    void administrativoMontaResumoFinanceiroProdutosStatusEPeriodo() {
        prepararDadosAdministrativos();
        LocalDateTime inicio = LocalDate.of(2026, 12, 1).atStartOfDay();
        LocalDateTime fim = LocalDate.of(2026, 12, 2).atStartOfDay();
        DashboardPeriodoFilter filtro = new DashboardPeriodoFilter();
        filtro.setDataInicial(inicio);
        filtro.setDataFinal(fim);
        filtro.setAgrupamento(AgrupamentoPeriodo.MENSAL);

        DashboardAdministrativoResponse resposta = service.administrativo(filtro);

        assertEquals(inicio, resposta.getDataInicial());
        assertEquals(fim, resposta.getDataFinal());
        assertEquals(AgrupamentoPeriodo.MENSAL, resposta.getAgrupamento());
        assertEquals(new BigDecimal("100.00"), resposta.getVendasPeriodo().getValorTotal());
        assertEquals(4L, resposta.getVendasPeriodo().getQuantidadePedidos());
        assertEquals(new BigDecimal("25.00"), resposta.getVendasPeriodo().getTicketMedio());
        assertEquals(new BigDecimal("80.00"), resposta.getResumoFinanceiro().getValorEntradasCaixa());
        assertEquals(new BigDecimal("12.00"), resposta.getResumoFinanceiro().getValorSaidasCaixa());
        assertEquals(2L, resposta.getResumoFinanceiro().getCaixasAbertos());
        assertEquals(1, resposta.getProdutosMaisVendidos().size());
        assertEquals(1, resposta.getVendasPorPagamento().size());
        assertEquals("%Y-%m", capturarFormato());
    }

    @Test
    void vendasSemLinhasUsamZerosECalculamTicketZero() {
        prepararDadosAdministrativos();
        when(repository.somarVendasFinalizadas(any(), any())).thenReturn(List.<Object[]>of());
        DashboardPeriodoFilter filtro = new DashboardPeriodoFilter();
        filtro.setDataInicial(LocalDateTime.of(2026, 12, 1, 0, 0));
        filtro.setDataFinal(LocalDateTime.of(2026, 12, 2, 0, 0));

        DashboardAdministrativoResponse resposta = service.administrativo(filtro);

        assertEquals(BigDecimal.ZERO.setScale(2), resposta.getVendasPeriodo().getValorTotal());
        assertEquals(0L, resposta.getVendasPeriodo().getQuantidadePedidos());
        assertEquals(BigDecimal.ZERO.setScale(2), resposta.getVendasPeriodo().getTicketMedio());
    }

    @Test
    void periodoNuloUsaMesAtualEDataFinalEObrigatoriaQuandoInicioInformado() {
        prepararDadosAdministrativos();
        service.administrativo(null);

        DashboardPeriodoFilter incompleto = new DashboardPeriodoFilter();
        incompleto.setDataInicial(LocalDateTime.of(2026, 12, 1, 0, 0));

        assertEquals(ErrorEnum.DASHBOARD_PERIODO_INVALIDO, assertThrows(BusinessException.class,
                () -> service.administrativo(incompleto)).getErrorEnum());
    }

    @Test
    void periodoInvertidoOuMaiorQue366DiasEInvalido() {
        DashboardPeriodoFilter invertido = filtro(LocalDateTime.of(2026, 12, 2, 0, 0),
                LocalDateTime.of(2026, 12, 1, 0, 0));
        DashboardPeriodoFilter longo = filtro(LocalDateTime.of(2025, 1, 1, 0, 0),
                LocalDateTime.of(2026, 1, 3, 0, 0));

        assertEquals(ErrorEnum.DASHBOARD_PERIODO_INVALIDO, assertThrows(BusinessException.class,
                () -> service.administrativo(invertido)).getErrorEnum());
        assertEquals(ErrorEnum.DASHBOARD_PERIODO_INVALIDO, assertThrows(BusinessException.class,
                () -> service.administrativo(longo)).getErrorEnum());

        verify(repository, never()).somarVendasFinalizadas(any(), any());
    }

    private void prepararDadosAdministrativos() {
        when(repository.somarVendasFinalizadas(any(), any()))
                .thenReturn(List.<Object[]>of(new Object[]{4L, new BigDecimal("100.00")}));
        when(repository.contarPedidosPorStatus(any(), any())).thenReturn(List.<Object[]>of());
        when(repository.listarProdutosMaisVendidos(any(), any(), any(Integer.class)))
                .thenReturn(List.<Object[]>of(new Object[]{1, "Pizza", new BigDecimal("3"), new BigDecimal("60")}));
        when(repository.listarVendasPorPeriodo(any(), any(), any(String.class)))
                .thenReturn(List.<Object[]>of(new Object[]{"2026-12", 4L, new BigDecimal("100")}));
        when(repository.listarVendasPorPagamento(any(), any()))
                .thenReturn(List.<Object[]>of(new Object[]{2, "Dinheiro", 4L, new BigDecimal("100")}));
        when(repository.contarClientesCadastrados(any(), any())).thenReturn(3L);
        when(repository.listarEstoqueBaixo()).thenReturn(List.<Object[]>of());
        when(repository.somarEntradasCaixa(any(), any())).thenReturn(new BigDecimal("80"));
        when(repository.somarSaidasCaixa(any(), any())).thenReturn(new BigDecimal("12"));
        when(repository.contarCaixasPorStatus(StatusCaixa.ABERTO)).thenReturn(2L);
    }

    private String capturarFormato() {
        ArgumentCaptor<String> formato = ArgumentCaptor.forClass(String.class);
        verify(repository, org.mockito.Mockito.atLeastOnce()).listarVendasPorPeriodo(any(), any(), formato.capture());
        return formato.getAllValues().getFirst();
    }

    private static DashboardPeriodoFilter filtro(LocalDateTime inicio, LocalDateTime fim) {
        DashboardPeriodoFilter filtro = new DashboardPeriodoFilter();
        filtro.setDataInicial(inicio);
        filtro.setDataFinal(fim);
        return filtro;
    }
}

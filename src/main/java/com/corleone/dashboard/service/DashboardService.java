package com.corleone.dashboard.service;

import com.corleone.dashboard.dto.AgrupamentoPeriodo;
import com.corleone.dashboard.dto.DashboardAdministrativoResponse;
import com.corleone.dashboard.dto.DashboardOperacionalResponse;
import com.corleone.dashboard.dto.DashboardPeriodoFilter;
import com.corleone.dashboard.dto.EstoqueBaixoResumoResponse;
import com.corleone.dashboard.dto.PedidosPorStatusResponse;
import com.corleone.dashboard.dto.ProdutoMaisVendidoResponse;
import com.corleone.dashboard.dto.ResumoFinanceiroResponse;
import com.corleone.dashboard.dto.VendasPorPagamentoResponse;
import com.corleone.dashboard.dto.VendasPorPeriodoResponse;
import com.corleone.dashboard.dto.VendasResumoResponse;
import com.corleone.dashboard.repository.DashboardRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.enums.StatusCaixa;
import com.corleone.shared.enums.StatusEntrega;
import com.corleone.shared.enums.StatusMesa;
import com.corleone.shared.enums.StatusPedido;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final int LIMITE_PRODUTOS_MAIS_VENDIDOS = 10;
    private static final long MAX_DIAS_PERIODO = 366;

    private final DashboardRepository repository;

    public DashboardAdministrativoResponse administrativo(DashboardPeriodoFilter filtro) {
        Periodo periodo = resolverPeriodo(filtro);
        AgrupamentoPeriodo agrupamento = filtro != null && filtro.getAgrupamento() != null
                ? filtro.getAgrupamento()
                : AgrupamentoPeriodo.DIARIO;

        LocalDate hoje = LocalDate.now(DateUtils.BR_ZONE);
        LocalDateTime inicioDia = hoje.atStartOfDay();
        LocalDateTime fimDia = hoje.plusDays(1).atStartOfDay();
        LocalDateTime inicioMes = hoje.withDayOfMonth(1).atStartOfDay();

        VendasResumoResponse vendasPeriodo = montarVendas(periodo.inicio(), periodo.fim());
        VendasResumoResponse vendasDia = montarVendas(inicioDia, fimDia);
        VendasResumoResponse vendasMes = montarVendas(inicioMes, fimDia);

        return DashboardAdministrativoResponse.builder()
                .dataInicial(periodo.inicio())
                .dataFinal(periodo.fim())
                .agrupamento(agrupamento)
                .vendasPeriodo(vendasPeriodo)
                .vendasDiaAtual(vendasDia)
                .vendasMesAtual(vendasMes)
                .pedidosPorStatus(montarPedidosPorStatus(periodo.inicio(), periodo.fim()))
                .produtosMaisVendidos(montarProdutosMaisVendidos(periodo.inicio(), periodo.fim()))
                .vendasPorPeriodo(montarVendasPorPeriodo(periodo.inicio(), periodo.fim(), agrupamento))
                .vendasPorPagamento(montarVendasPorPagamento(periodo.inicio(), periodo.fim()))
                .clientesCadastradosPeriodo(repository.contarClientesCadastrados(periodo.inicio(), periodo.fim()))
                .estoqueBaixo(montarEstoqueBaixo())
                .resumoFinanceiro(ResumoFinanceiroResponse.builder()
                        .valorPedidosFinalizados(vendasPeriodo.getValorTotal())
                        .valorEntradasCaixa(nuloParaZero(repository.somarEntradasCaixa(periodo.inicio(), periodo.fim())))
                        .valorSaidasCaixa(nuloParaZero(repository.somarSaidasCaixa(periodo.inicio(), periodo.fim())))
                        .caixasAbertos(repository.contarCaixasPorStatus(StatusCaixa.ABERTO))
                        .build())
                .build();
    }

    public DashboardOperacionalResponse operacional() {
        long aguardando = repository.countByStatus(StatusPedido.ABERTO);
        long emPreparo = repository.countByStatus(StatusPedido.EM_PREPARO);
        long prontos = repository.countByStatus(StatusPedido.PRONTO);
        long emEntrega = repository.countByStatus(StatusPedido.EM_ENTREGA);

        return DashboardOperacionalResponse.builder()
                .pedidosAguardandoPreparo(aguardando)
                .pedidosEmPreparo(emPreparo)
                .pedidosProntos(prontos)
                .pedidosEmAndamento(aguardando + emPreparo + prontos + emEntrega)
                .entregasPendentes(repository.contarEntregasPorStatus(StatusEntrega.AGUARDANDO))
                .entregasEmAndamento(repository.contarEntregasPorStatus(StatusEntrega.SAIU))
                .mesasLivres(repository.contarMesasAtivasPorStatus(StatusMesa.LIVRE))
                .mesasOcupadas(repository.contarMesasAtivasPorStatus(StatusMesa.OCUPADA))
                .mesasReservadas(repository.contarMesasAtivasPorStatus(StatusMesa.RESERVADA))
                .caixasAbertos(repository.contarCaixasPorStatus(StatusCaixa.ABERTO))
                .build();
    }

    private Periodo resolverPeriodo(DashboardPeriodoFilter filtro) {
        LocalDate hoje = LocalDate.now(DateUtils.BR_ZONE);
        LocalDateTime padraoInicio = hoje.withDayOfMonth(1).atStartOfDay();
        LocalDateTime padraoFim = hoje.plusDays(1).atStartOfDay();

        if (filtro == null || (filtro.getDataInicial() == null && filtro.getDataFinal() == null)) {
            return new Periodo(padraoInicio, padraoFim);
        }

        if (filtro.getDataInicial() == null || filtro.getDataFinal() == null) {
            throw new BusinessException(ErrorEnum.DASHBOARD_PERIODO_INVALIDO);
        }

        LocalDateTime inicio = filtro.getDataInicial();
        LocalDateTime fim = filtro.getDataFinal();

        if (!inicio.isBefore(fim)) {
            throw new BusinessException(ErrorEnum.DASHBOARD_PERIODO_INVALIDO);
        }

        long dias = ChronoUnit.DAYS.between(inicio.toLocalDate(), fim.toLocalDate());
        if (dias > MAX_DIAS_PERIODO) {
            throw new BusinessException(ErrorEnum.DASHBOARD_PERIODO_INVALIDO);
        }

        return new Periodo(inicio, fim);
    }

    private VendasResumoResponse montarVendas(LocalDateTime inicio, LocalDateTime fim) {
        List<Object[]> linhas = repository.somarVendasFinalizadas(inicio, fim);
        long quantidade = 0L;
        BigDecimal valor = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (linhas != null && !linhas.isEmpty() && linhas.getFirst() != null && linhas.getFirst().length >= 2) {
            Object[] resultado = linhas.getFirst();
            quantidade = resultado[0] == null ? 0L : ((Number) resultado[0]).longValue();
            valor = toBigDecimal(resultado[1]).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal ticket = quantidade == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : valor.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);

        return VendasResumoResponse.builder()
                .valorTotal(valor)
                .quantidadePedidos(quantidade)
                .ticketMedio(ticket)
                .build();
    }

    private List<PedidosPorStatusResponse> montarPedidosPorStatus(LocalDateTime inicio, LocalDateTime fim) {
        List<Object[]> linhas = repository.contarPedidosPorStatus(inicio, fim);

        return Arrays.stream(StatusPedido.values())
                .map(status -> PedidosPorStatusResponse.builder()
                        .status(status)
                        .quantidade(linhas.stream()
                                .filter(linha -> status.equals(linha[0]))
                                .map(linha -> ((Number) linha[1]).longValue())
                                .findFirst()
                                .orElse(0L))
                        .build())
                .toList();
    }

    private List<ProdutoMaisVendidoResponse> montarProdutosMaisVendidos(LocalDateTime inicio, LocalDateTime fim) {
        return repository.listarProdutosMaisVendidos(inicio, fim, LIMITE_PRODUTOS_MAIS_VENDIDOS)
                .stream()
                .map(linha -> ProdutoMaisVendidoResponse.builder()
                        .produtoId(((Number) linha[0]).intValue())
                        .produto((String) linha[1])
                        .quantidade(toBigDecimal(linha[2]))
                        .valor(toBigDecimal(linha[3]).setScale(2, RoundingMode.HALF_UP))
                        .build())
                .toList();
    }

    private List<VendasPorPeriodoResponse> montarVendasPorPeriodo(
            LocalDateTime inicio,
            LocalDateTime fim,
            AgrupamentoPeriodo agrupamento) {
        String formato = switch (agrupamento) {
            case DIARIO -> "%Y-%m-%d";
            case SEMANAL -> "%x-W%v";
            case MENSAL -> "%Y-%m";
        };

        return repository.listarVendasPorPeriodo(inicio, fim, formato)
                .stream()
                .map(linha -> VendasPorPeriodoResponse.builder()
                        .periodo(String.valueOf(linha[0]))
                        .quantidadePedidos(((Number) linha[1]).longValue())
                        .valorTotal(toBigDecimal(linha[2]).setScale(2, RoundingMode.HALF_UP))
                        .build())
                .toList();
    }

    private List<VendasPorPagamentoResponse> montarVendasPorPagamento(LocalDateTime inicio, LocalDateTime fim) {
        return repository.listarVendasPorPagamento(inicio, fim)
                .stream()
                .map(linha -> VendasPorPagamentoResponse.builder()
                        .pagamentoId(linha[0] == null ? null : ((Number) linha[0]).intValue())
                        .pagamento((String) linha[1])
                        .quantidadePedidos(((Number) linha[2]).longValue())
                        .valorTotal(toBigDecimal(linha[3]).setScale(2, RoundingMode.HALF_UP))
                        .build())
                .toList();
    }

    private List<EstoqueBaixoResumoResponse> montarEstoqueBaixo() {
        return repository.listarEstoqueBaixo()
                .stream()
                .map(linha -> EstoqueBaixoResumoResponse.builder()
                        .produtoId(((Number) linha[0]).intValue())
                        .produto((String) linha[1])
                        .quantidadeAtual(toBigDecimal(linha[2]))
                        .estoqueMinimo(toBigDecimal(linha[3]))
                        .build())
                .toList();
    }

    private BigDecimal toBigDecimal(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        if (valor instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        return new BigDecimal(valor.toString());
    }

    private BigDecimal nuloParaZero(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : valor.setScale(2, RoundingMode.HALF_UP);
    }

    private record Periodo(LocalDateTime inicio, LocalDateTime fim) {
    }
}

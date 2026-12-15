package com.corleone.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Indicadores administrativos. Vendas usam apenas pedidos FINALIZADOS.")
public class DashboardAdministrativoResponse {

    @Schema(description = "Início inclusivo usado na consulta.")
    private LocalDateTime dataInicial;

    @Schema(description = "Fim exclusivo usado na consulta.")
    private LocalDateTime dataFinal;

    @Schema(description = "Agrupamento aplicado nas vendas por período.")
    private AgrupamentoPeriodo agrupamento;

    @Schema(description = "Vendas no período filtrado.")
    private VendasResumoResponse vendasPeriodo;

    @Schema(description = "Vendas do dia corrente (America/Sao_Paulo), independente do filtro.")
    private VendasResumoResponse vendasDiaAtual;

    @Schema(description = "Vendas do mês corrente (America/Sao_Paulo), independente do filtro.")
    private VendasResumoResponse vendasMesAtual;

    private List<PedidosPorStatusResponse> pedidosPorStatus;

    private List<ProdutoMaisVendidoResponse> produtosMaisVendidos;

    private List<VendasPorPeriodoResponse> vendasPorPeriodo;

    private List<VendasPorPagamentoResponse> vendasPorPagamento;

    @Schema(description = "Clientes ativos cadastrados no período (cli_dt_criacao).")
    private Long clientesCadastradosPeriodo;

    private List<EstoqueBaixoResumoResponse> estoqueBaixo;

    private ResumoFinanceiroResponse resumoFinanceiro;
}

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

    @Schema(description = "Início inclusivo usado na consulta.", example = "2026-03-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(description = "Fim exclusivo usado na consulta.", example = "2026-04-01T00:00:00")
    private LocalDateTime dataFinal;

    @Schema(description = "Agrupamento aplicado nas vendas por período.", example = "DIARIO")
    private AgrupamentoPeriodo agrupamento;

    @Schema(description = "Vendas no período filtrado.")
    private VendasResumoResponse vendasPeriodo;

    @Schema(description = "Vendas do dia corrente (America/Sao_Paulo), independente do filtro.")
    private VendasResumoResponse vendasDiaAtual;

    @Schema(description = "Vendas do mês corrente (America/Sao_Paulo), independente do filtro.")
    private VendasResumoResponse vendasMesAtual;

    @Schema(description = "Quantidade de pedidos por status, pela data de criação no período filtrado.")
    private List<PedidosPorStatusResponse> pedidosPorStatus;

    @Schema(description = "Top 10 produtos em pedidos FINALIZADOS do período, por quantidade. Empate desempata por produtoId.")
    private List<ProdutoMaisVendidoResponse> produtosMaisVendidos;

    @Schema(description = "Vendas de pedidos FINALIZADOS agrupadas pelo período informado.")
    private List<VendasPorPeriodoResponse> vendasPorPeriodo;

    @Schema(description = "Vendas de pedidos FINALIZADOS por forma de pagamento do pedido.")
    private List<VendasPorPagamentoResponse> vendasPorPagamento;

    @Schema(description = "Clientes ativos cadastrados no período (cli_dt_criacao).", example = "12")
    private Long clientesCadastradosPeriodo;

    @Schema(description = "Produtos com saldo atual menor ou igual ao estoque mínimo cadastrado.")
    private List<EstoqueBaixoResumoResponse> estoqueBaixo;

    @Schema(description = "Pedidos finalizados e movimentos de caixa no período. Fontes distintas; não são lucro.")
    private ResumoFinanceiroResponse resumoFinanceiro;
}

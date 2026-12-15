package com.corleone.dashboard.docs;

import com.corleone.dashboard.dto.DashboardAdministrativoResponse;
import com.corleone.dashboard.dto.DashboardOperacionalResponse;
import com.corleone.dashboard.dto.DashboardPeriodoFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;

@Tag(name = "Dashboard", description = "Indicadores administrativos e operacionais da Corleone.")
public interface DashboardApi {

    @Operation(
            summary = "Dashboard administrativo",
            description = """
                    Retorna indicadores financeiros e de desempenho.
                    Vendas usam apenas pedidos FINALIZADOS (ped_total). Cancelados não entram.
                    Ticket médio usa o mesmo conjunto no numerador e no denominador.
                    Vendas por pagamento usam a forma de pagamento do pedido, não o caixa.
                    Resumo financeiro separa valor de pedidos e movimentos de caixa; não são lucro.
                    Estoque baixo: saldo atual <= estoque mínimo quando o mínimo está cadastrado.
                    Ranking: top 10 por quantidade, desempate por produtoId.
                    Período padrão: mês corrente até o fim do dia atual (America/Sao_Paulo), início inclusivo e fim exclusivo.
                    Semana ISO começa na segunda-feira.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Indicadores retornados.",
            content = @Content(schema = @Schema(implementation = DashboardAdministrativoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Período inválido.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<DashboardAdministrativoResponse> administrativo(@ParameterObject DashboardPeriodoFilter filtro);

    @Operation(
            summary = "Dashboard operacional",
            description = """
                    Snapshot atual da operação: pedidos em andamento, entregas, mesas e caixas abertos.
                    Não expõe valores financeiros. Usa apenas status existentes no sistema.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Snapshot retornado.",
            content = @Content(schema = @Schema(implementation = DashboardOperacionalResponse.class)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<DashboardOperacionalResponse> operacional();
}

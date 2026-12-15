package com.corleone.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Resumo de vendas de pedidos FINALIZADOS. Cancelados não entram.")
public class VendasResumoResponse {

    @Schema(description = "Soma de ped_total dos pedidos finalizados.", example = "1250.50")
    private BigDecimal valorTotal;

    @Schema(description = "Quantidade de pedidos finalizados.", example = "42")
    private Long quantidadePedidos;

    @Schema(description = "valorTotal / quantidadePedidos do mesmo conjunto. Zero quando não há pedidos.", example = "29.77")
    private BigDecimal ticketMedio;
}

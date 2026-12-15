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
@Schema(description = "Vendas de pedidos FINALIZADOS agrupadas. Rótulo diário yyyy-MM-dd, semanal yyyy-Www, mensal yyyy-MM.")
public class VendasPorPeriodoResponse {

    @Schema(description = "Rótulo do agrupamento: yyyy-MM-dd, yyyy-Www ou yyyy-MM.", example = "2026-03-15")
    private String periodo;

    @Schema(description = "Quantidade de pedidos FINALIZADOS no agrupamento.", example = "8")
    private Long quantidadePedidos;

    @Schema(description = "Soma de ped_total no agrupamento.", example = "420.00")
    private BigDecimal valorTotal;
}

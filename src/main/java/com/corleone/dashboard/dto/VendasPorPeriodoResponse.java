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

    @Schema(example = "2026-03-15")
    private String periodo;

    @Schema(example = "8")
    private Long quantidadePedidos;

    @Schema(example = "420.00")
    private BigDecimal valorTotal;
}

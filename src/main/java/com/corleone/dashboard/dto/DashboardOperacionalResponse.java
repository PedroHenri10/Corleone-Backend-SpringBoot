package com.corleone.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Snapshot operacional atual. Sem valores financeiros.")
public class DashboardOperacionalResponse {

    @Schema(description = "Pedidos ABERTO (aguardando preparo).")
    private Long pedidosAguardandoPreparo;

    @Schema(description = "Pedidos EM_PREPARO.")
    private Long pedidosEmPreparo;

    @Schema(description = "Pedidos PRONTO.")
    private Long pedidosProntos;

    @Schema(description = "Pedidos ABERTO + EM_PREPARO + PRONTO + EM_ENTREGA.")
    private Long pedidosEmAndamento;

    @Schema(description = "Entregas AGUARDANDO.")
    private Long entregasPendentes;

    @Schema(description = "Entregas SAIU.")
    private Long entregasEmAndamento;

    @Schema(description = "Mesas ativas LIVRE.")
    private Long mesasLivres;

    @Schema(description = "Mesas ativas OCUPADA.")
    private Long mesasOcupadas;

    @Schema(description = "Mesas ativas RESERVADA.")
    private Long mesasReservadas;

    @Schema(description = "Quantidade de caixas ABERTO.")
    private Long caixasAbertos;
}

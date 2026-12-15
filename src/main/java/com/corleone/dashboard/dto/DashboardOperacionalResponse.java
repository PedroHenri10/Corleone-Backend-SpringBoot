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

    @Schema(description = "Pedidos ABERTO (aguardando preparo).", example = "3")
    private Long pedidosAguardandoPreparo;

    @Schema(description = "Pedidos EM_PREPARO.", example = "5")
    private Long pedidosEmPreparo;

    @Schema(description = "Pedidos PRONTO.", example = "2")
    private Long pedidosProntos;

    @Schema(description = "Pedidos ABERTO + EM_PREPARO + PRONTO + EM_ENTREGA.", example = "12")
    private Long pedidosEmAndamento;

    @Schema(description = "Entregas AGUARDANDO.", example = "4")
    private Long entregasPendentes;

    @Schema(description = "Entregas SAIU.", example = "1")
    private Long entregasEmAndamento;

    @Schema(description = "Mesas ativas LIVRE.", example = "8")
    private Long mesasLivres;

    @Schema(description = "Mesas ativas OCUPADA.", example = "6")
    private Long mesasOcupadas;

    @Schema(description = "Mesas ativas RESERVADA.", example = "2")
    private Long mesasReservadas;

    @Schema(description = "Quantidade de caixas ABERTO.", example = "1")
    private Long caixasAbertos;
}

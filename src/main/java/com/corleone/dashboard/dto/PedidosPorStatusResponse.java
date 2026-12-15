package com.corleone.dashboard.dto;

import com.corleone.shared.enums.StatusPedido;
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
@Schema(description = "Quantidade de pedidos por status no período filtrado (data de criação).")
public class PedidosPorStatusResponse {

    @Schema(description = "Status do pedido.", example = "FINALIZADO")
    private StatusPedido status;

    @Schema(description = "Quantidade de pedidos com esse status.", example = "10")
    private Long quantidade;
}

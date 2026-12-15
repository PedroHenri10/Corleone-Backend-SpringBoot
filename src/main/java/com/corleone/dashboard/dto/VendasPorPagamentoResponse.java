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
@Schema(description = "Vendas por forma de pagamento do pedido (cadastro pagamento). Não usa lançamentos de caixa.")
public class VendasPorPagamentoResponse {

    @Schema(description = "Identificador da forma de pagamento.", example = "1")
    private Integer pagamentoId;

    @Schema(description = "Nome da forma de pagamento.", example = "PIX")
    private String pagamento;

    @Schema(description = "Quantidade de pedidos FINALIZADOS com essa forma.", example = "15")
    private Long quantidadePedidos;

    @Schema(description = "Soma de ped_total desses pedidos.", example = "680.00")
    private BigDecimal valorTotal;
}

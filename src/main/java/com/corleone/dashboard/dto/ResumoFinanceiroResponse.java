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
@Schema(description = """
        Fontes distintas: valorPedidosFinalizados vem de pedido.total com status FINALIZADO;
        entradas/saídas de caixa vêm de lancamento_caixa no período. Não são lucro nem devem ser somadas.
        """)
public class ResumoFinanceiroResponse {

    @Schema(description = "Soma de ped_total dos pedidos FINALIZADOS no período.", example = "1250.50")
    private BigDecimal valorPedidosFinalizados;

    @Schema(description = "Soma de ENTRADA e SUPRIMENTO em lançamentos de caixa no período.", example = "900.00")
    private BigDecimal valorEntradasCaixa;

    @Schema(description = "Soma de SAIDA e SANGRIA em lançamentos de caixa no período.", example = "150.00")
    private BigDecimal valorSaidasCaixa;

    @Schema(description = "Quantidade de caixas com status ABERTO agora.", example = "1")
    private Long caixasAbertos;
}

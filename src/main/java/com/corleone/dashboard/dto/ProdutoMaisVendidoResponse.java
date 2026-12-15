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
@Schema(description = "Produto mais vendido em pedidos FINALIZADOS do período.")
public class ProdutoMaisVendidoResponse {

    @Schema(description = "Identificador do produto.", example = "1")
    private Integer produtoId;

    @Schema(description = "Nome do produto.", example = "Pizza Calabresa")
    private String produto;

    @Schema(description = "Soma das quantidades dos itens.", example = "35.000")
    private BigDecimal quantidade;

    @Schema(description = "Soma dos subtotais dos itens.", example = "875.00")
    private BigDecimal valor;
}

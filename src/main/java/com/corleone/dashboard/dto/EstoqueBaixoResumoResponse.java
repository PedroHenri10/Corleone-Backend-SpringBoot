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
@Schema(description = "Produto com saldo atual menor ou igual ao estoque mínimo cadastrado.")
public class EstoqueBaixoResumoResponse {

    @Schema(description = "Identificador do produto.", example = "3")
    private Integer produtoId;

    @Schema(description = "Nome do produto.", example = "Refrigerante 2L")
    private String produto;

    @Schema(description = "Saldo atual em estoque.", example = "2.000")
    private BigDecimal quantidadeAtual;

    @Schema(description = "Estoque mínimo cadastrado no produto.", example = "5.000")
    private BigDecimal estoqueMinimo;
}

package com.corleone.produto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Ingrediente utilizado no produto.")
public class ProdutoIngredienteRequest {

    @NotNull
    @Positive
    @Schema(example = "3")
    private Integer ingredienteId;

    @NotNull
    @DecimalMin("0.001")
    @Digits(integer = 7, fraction = 3)
    @Schema(example = "0.250")
    private BigDecimal quantidade;

    @NotBlank
    @Size(max = 20)
    @Schema(example = "KG")
    private String unidade;

}
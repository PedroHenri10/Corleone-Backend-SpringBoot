package com.corleone.tamanho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para cadastro e atualização de tamanho.")
public class TamanhoRequest {

    @NotBlank(message = "O nome do tamanho é obrigatório.")
    @Size(max = 50, message = "O nome do tamanho deve ter no máximo 50 caracteres.")
    @Schema(description = "Nome do tamanho.", example = "Grande", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @NotNull(message = "O fator de preço é obrigatório.")
    @DecimalMin(value = "0.01", message = "O fator de preço deve ser maior que zero.")
    @Schema(description = "Fator multiplicador do preço.", example = "1.50", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal fatorPreco;

}
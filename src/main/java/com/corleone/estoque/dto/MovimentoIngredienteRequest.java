package com.corleone.estoque.dto;

import com.corleone.shared.enums.TipoMovimentacao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
@Schema(description = "Dados para movimentar o estoque de um ingrediente.")
public class MovimentoIngredienteRequest {

    @NotNull(message = "O ingrediente é obrigatório.")
    @Positive(message = "O ingrediente deve ser maior que zero.")
    @Schema(description = "Ingrediente.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer ingredienteId;

    @NotNull(message = "O funcionário é obrigatório.")
    @Positive(message = "O funcionário deve ser maior que zero.")
    @Schema(description = "Funcionário responsável.", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer funcionarioId;

    @Schema(description = "Ignorado. O tipo é definido pelo endpoint: ENTRADA, SAIDA ou AJUSTE.", example = "ENTRADA")
    private TipoMovimentacao tipo;

    @NotNull(message = "A quantidade é obrigatória.")
    @DecimalMin(value = "0.00", message = "A quantidade não pode ser negativa.")
    @Schema(description = "Quantidade. Entrada e saída exigem valor maior que zero. O ajuste aceita zero.", example = "1.500", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal quantidade;

    @NotNull(message = "O valor unitário é obrigatório.")
    @DecimalMin(value = "0.00", message = "O valor unitário não pode ser negativo.")
    @Schema(description = "Valor unitário.", example = "4.20", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal valorUnitario;

    @Size(max = 50, message = "O documento deve ter no máximo 50 caracteres.")
    @Schema(description = "Documento.", example = "NF-12345")
    private String documento;

    @Size(max = 255, message = "A observação deve ter no máximo 255 caracteres.")
    @Schema(description = "Observação.")
    private String observacao;
}

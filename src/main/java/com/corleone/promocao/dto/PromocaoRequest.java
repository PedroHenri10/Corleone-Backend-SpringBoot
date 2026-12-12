package com.corleone.promocao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO utilizado para cadastro e atualização de promoções.")
public class PromocaoRequest {

    @NotNull(message = "O produto é obrigatório.")
    @Positive(message = "O produto deve ser maior que zero.")
    @Schema(description = "ID do produto que receberá a promoção.", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer produtoId;

    @NotBlank(message = "O nome da promoção é obrigatório.")
    @Size(max = 120, message = "O nome da promoção deve ter no máximo 120 caracteres.")
    @Schema(description = "Nome da promoção.", example = "Pizza do Dia")
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    @Schema(description = "Descrição da promoção.", example = "20% de desconto na pizza selecionada.")
    private String descricao;

    @NotNull(message = "O percentual é obrigatório.")
    @DecimalMin(value = "0.01", message = "O percentual deve ser maior que zero.")
    @DecimalMax(value = "100.00", message = "O percentual não pode ser maior que 100.")
    @Schema(description = "Percentual de desconto da promoção.", example = "20.00")
    private BigDecimal percentual;

    @NotNull(message = "A data de início é obrigatória.")
    @Schema(description = "Data e hora de início da promoção.", example = "2026-08-20T18:00:00")
    private LocalDateTime dataInicio;

    @NotNull(message = "A data de fim é obrigatória.")
    @Schema(description = "Data e hora de término da promoção.", example = "2026-08-20T23:30:00")
    private LocalDateTime dataFim;

    @Schema(description = "Indica se a promoção está ativa.", example = "true")
    private Boolean ativa;
}
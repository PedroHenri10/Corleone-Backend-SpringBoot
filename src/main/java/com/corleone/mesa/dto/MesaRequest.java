package com.corleone.mesa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Dados para cadastro e atualização de uma mesa.")
public class MesaRequest {

    @NotNull(message = "O número da mesa é obrigatório.")
    @Positive(message = "O número da mesa deve ser maior que zero.")
    @Schema(description = "Número da mesa.", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer numero;

    @Positive(message = "A capacidade da mesa deve ser maior que zero.")
    @Schema(description = "Capacidade total da mesa. Quando omitida na atualização, a capacidade atual é removida.", example = "4")
    private Integer capacidade;
}

package com.corleone.pagamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para cadastro e atualização de uma forma de pagamento.")
public class PagamentoRequest {

    @NotBlank(message = "O nome da forma de pagamento é obrigatório.")
    @Size(max = 60, message = "O nome da forma de pagamento deve ter no máximo 60 caracteres.")
    @Schema(description = "Nome da forma de pagamento.", example = "Cartão de Crédito", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @NotNull(message = "Informe se a forma de pagamento requer troco.")
    @Schema(description = "Indica se a forma de pagamento requer troco.", example = "false", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean requerTroco;
}

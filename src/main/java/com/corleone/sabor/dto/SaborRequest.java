package com.corleone.sabor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para cadastro e atualização de um sabor.")
public class SaborRequest {

    @NotBlank(message = "O nome do sabor é obrigatório.")
    @Size(max = 100, message = "O nome do sabor deve ter no máximo 100 caracteres.")
    @Schema(description = "Nome do sabor.", example = "Calabresa", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    @Schema(description = "Descrição do sabor.", example = "Calabresa, cebola e mussarela.")
    private String descricao;
}
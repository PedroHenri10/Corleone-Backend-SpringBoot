package com.corleone.mesa.dto;

import com.corleone.shared.enums.StatusMesa;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Dados completos de uma mesa.")
public class MesaResponse {

    @Schema(description = "Identificador da mesa.", example = "1")
    private Integer id;

    @Schema(description = "Número da mesa.", example = "10")
    private Integer numero;

    @Schema(description = "Capacidade total da mesa.", example = "4")
    private Integer capacidade;

    @Schema(description = "Status da mesa.", example = "LIVRE")
    private StatusMesa status;

    @Schema(description = "Indica se a mesa está ativa.", example = "true")
    private Boolean ativo;

    @Schema(description = "Data de criação da mesa.", example = "2026-12-08T09:00:00")
    private LocalDateTime dataCriacao;

    @Schema(description = "Data da última atualização da mesa.", example = "2026-12-08T09:30:00")
    private LocalDateTime dataAtualizacao;
}

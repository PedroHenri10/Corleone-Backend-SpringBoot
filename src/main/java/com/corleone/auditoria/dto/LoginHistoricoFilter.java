package com.corleone.auditoria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Filtros do histórico de login. Todos opcionais.")
public class LoginHistoricoFilter {

    @Schema(description = "Usuário autenticado.", example = "1")
    private Integer usuarioId;

    @Schema(description = "Data inicial, inclusive.", example = "2026-03-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(description = "Data final, exclusiva.", example = "2026-04-01T00:00:00")
    private LocalDateTime dataFinal;
}

package com.corleone.auditoria.dto;

import com.corleone.shared.enums.AcaoLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Filtros do log de auditoria. Todos opcionais.")
public class LogSistemaFilter {

    @Schema(example = "1")
    private Integer usuarioId;

    @Schema(example = "LOGIN")
    private AcaoLog acao;

    @Schema(example = "mesa")
    private String tabela;

    @Schema(example = "10")
    private Integer registroId;

    @Schema(example = "2026-03-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(example = "2026-04-01T00:00:00")
    private LocalDateTime dataFinal;
}

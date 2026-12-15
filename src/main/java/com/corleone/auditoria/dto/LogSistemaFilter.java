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

    @Schema(description = "Usuário que originou a ação.", example = "1")
    private Integer usuarioId;

    @Schema(description = "Tipo da ação.", example = "LOGIN")
    private AcaoLog acao;

    @Schema(description = "Nome da tabela persistida.", example = "mesa")
    private String tabela;

    @Schema(description = "Identificador do registro na tabela.", example = "10")
    private Integer registroId;

    @Schema(description = "Data inicial, inclusive.", example = "2026-03-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(description = "Data final, exclusiva.", example = "2026-04-01T00:00:00")
    private LocalDateTime dataFinal;
}

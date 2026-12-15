package com.corleone.auditoria.dto;

import com.corleone.shared.enums.AcaoLog;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Registro de auditoria. Não contém senha nem token.")
public class LogSistemaResponse {

    private Integer id;
    private Integer usuarioId;
    private String nomeUsuario;
    private String tabela;
    private AcaoLog acao;
    private Integer registroId;
    private String descricao;
    private String ip;
    private String valorAntigo;
    private String valorNovo;
    private LocalDateTime data;
}

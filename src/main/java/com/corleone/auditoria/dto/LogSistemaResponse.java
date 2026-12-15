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

    @Schema(description = "Identificador do log.", example = "1")
    private Integer id;

    @Schema(description = "Usuário que originou a ação, quando identificado.", example = "1")
    private Integer usuarioId;

    @Schema(description = "Login ou nome registrado no momento da ação.", example = "admin")
    private String nomeUsuario;

    @Schema(description = "Tabela persistida. Nulo em LOGIN e LOGOUT.", example = "mesa")
    private String tabela;

    @Schema(description = "Tipo da ação.", example = "UPDATE")
    private AcaoLog acao;

    @Schema(description = "Identificador do registro na tabela. Nulo em LOGIN e LOGOUT.", example = "10")
    private Integer registroId;

    @Schema(description = "Descrição resumida da operação.", example = "Mesa 4 atualizada.")
    private String descricao;

    @Schema(description = "Endereço IP de origem, quando disponível.", example = "192.168.0.10")
    private String ip;

    @Schema(description = "Valores anteriores em JSON. Nulo em INSERT, LOGIN e LOGOUT.")
    private String valorAntigo;

    @Schema(description = "Valores novos em JSON. Nulo em DELETE, LOGIN e LOGOUT.")
    private String valorNovo;

    @Schema(description = "Data e hora do registro.", example = "2026-03-15T14:30:00")
    private LocalDateTime data;
}

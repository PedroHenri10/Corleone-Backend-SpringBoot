package com.corleone.auditoria.dto;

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
@Schema(description = "Login bem-sucedido. Sem senha e sem token.")
public class LoginHistoricoResponse {

    @Schema(description = "Identificador do registro de login.", example = "1")
    private Integer id;

    @Schema(description = "Usuário autenticado.", example = "1")
    private Integer usuarioId;

    @Schema(description = "Login usado na autenticação.", example = "admin")
    private String login;

    @Schema(description = "Endereço IP de origem, quando disponível.", example = "192.168.0.10")
    private String ip;

    @Schema(description = "Navegador ou user-agent informado no login.", example = "Mozilla/5.0")
    private String navegador;

    @Schema(description = "Data e hora do login.", example = "2026-03-15T08:12:00")
    private LocalDateTime data;
}

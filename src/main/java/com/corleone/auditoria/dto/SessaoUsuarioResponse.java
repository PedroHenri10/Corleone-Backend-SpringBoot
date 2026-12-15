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
@Schema(description = "Sessão de usuário. O token não é retornado.")
public class SessaoUsuarioResponse {

    @Schema(description = "Identificador da sessão.", example = "1")
    private Integer id;

    @Schema(description = "Usuário da sessão.", example = "1")
    private Integer usuarioId;

    @Schema(description = "Login do usuário.", example = "admin")
    private String login;

    @Schema(description = "Endereço IP de origem, quando disponível.", example = "192.168.0.10")
    private String ip;

    @Schema(description = "Início da sessão.", example = "2026-03-15T08:12:00")
    private LocalDateTime inicio;

    @Schema(description = "Fim da sessão. Nulo enquanto a sessão estiver ativa.", example = "2026-03-15T18:00:00")
    private LocalDateTime fim;

    @Schema(description = "Indica se a sessão ainda está ativa.", example = "true")
    private Boolean ativa;
}

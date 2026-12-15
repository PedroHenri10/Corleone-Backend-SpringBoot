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

    private Integer id;
    private Integer usuarioId;
    private String login;
    private String ip;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private Boolean ativa;
}

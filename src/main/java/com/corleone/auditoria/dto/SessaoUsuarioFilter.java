package com.corleone.auditoria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Filtros de sessão. Token nunca é exposto.")
public class SessaoUsuarioFilter {

    @Schema(description = "Usuário da sessão.", example = "1")
    private Integer usuarioId;

    @Schema(description = "true lista sessões ativas; false lista encerradas; omitido lista todas.", example = "true")
    private Boolean ativa;
}

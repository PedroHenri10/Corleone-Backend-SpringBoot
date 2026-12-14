package com.corleone.usuario.dto;

import io.swagger.v3.oas.annotations.Parameter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UsuarioFilter {

    @Parameter(description = "Omitido ou true: apenas ativos. false: apenas inativos.", example = "true")
    private Boolean ativo;
}

package com.corleone.tamanho.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Filtros de tamanho. Sem ativo, somente tamanhos ativos são retornados.")
public class TamanhoFiltro {

    @Schema(description = "Busca parcial pelo nome.", example = "Gran")
    private String nome;

    @Schema(description = "true lista ativos; false lista inativos; omitido lista somente ativos.", example = "true")
    private Boolean ativo;
}

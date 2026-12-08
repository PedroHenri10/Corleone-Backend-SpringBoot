package com.corleone.mesa.dto;

import com.corleone.shared.enums.StatusMesa;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Filtros de pesquisa de mesas. Todos os campos são opcionais.")
public class MesaFilter {

    @Schema(description = "Número exato da mesa.", example = "10")
    private Integer numero;

    @Schema(description = "Capacidade exata da mesa.", example = "4")
    private Integer capacidade;

    @Schema(description = "Status da mesa.", example = "LIVRE")
    private StatusMesa status;

    @Schema(
            description = "Situação da mesa. Omitido ou ausente: apenas ativas. true: apenas ativas. false: apenas inativas.",
            example = "true"
    )
    private Boolean ativo;
}

package com.corleone.pagamento.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Filtros de pesquisa de formas de pagamento. Todos os campos são opcionais.")
public class PagamentoFilter {

    @Schema(description = "Nome ou parte do nome da forma de pagamento.", example = "Cartão")
    private String nome;

    @Schema(
            description = "Situação da forma de pagamento. Omitido ou ausente: apenas ativas. true: apenas ativas. false: apenas inativas.",
            example = "true"
    )
    private Boolean ativo;
}

package com.corleone.estoque.dto;

import com.corleone.shared.enums.TipoMovimentacao;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = "Filtros do histórico de movimentação de produto. Todos são opcionais.")
public class EstoqueFilter {

    @Schema(description = "Produto.", example = "1")
    private Integer produtoId;

    @Schema(description = "Funcionário.", example = "2")
    private Integer funcionarioId;

    @Schema(description = "Trecho do documento.", example = "NF-123")
    private String documento;

    @Schema(description = "Tipo da movimentação.", example = "ENTRADA")
    private TipoMovimentacao tipo;

    @Schema(description = "Data inicial, inclusive.", example = "2026-01-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(description = "Data final, inclusive.", example = "2026-12-31T23:59:59")
    private LocalDateTime dataFinal;
}

package com.corleone.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Schema(description = """
        Filtro do dashboard administrativo.
        Sem datas: usa o mês corrente no fuso America/Sao_Paulo (início inclusivo, fim exclusivo após o dia atual).
        Sem agrupamento: DIARIO. Semana inicia na segunda-feira (ISO).
        """)
public class DashboardPeriodoFilter {

    @Schema(description = "Início inclusivo do período.", example = "2026-03-01T00:00:00")
    private LocalDateTime dataInicial;

    @Schema(description = "Fim exclusivo do período.", example = "2026-04-01T00:00:00")
    private LocalDateTime dataFinal;

    @Schema(description = "Agrupamento das vendas por período.", example = "DIARIO")
    private AgrupamentoPeriodo agrupamento;
}

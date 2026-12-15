package com.corleone.dashboard.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Agrupamento das vendas por período. Semana inicia na segunda-feira (ISO).")
public enum AgrupamentoPeriodo {
    DIARIO,
    SEMANAL,
    MENSAL
}

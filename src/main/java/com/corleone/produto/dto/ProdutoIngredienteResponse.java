package com.corleone.produto.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProdutoIngredienteResponse {
    private Integer id;

    private String nome;

    private BigDecimal quantidade;

    private String unidade;
}

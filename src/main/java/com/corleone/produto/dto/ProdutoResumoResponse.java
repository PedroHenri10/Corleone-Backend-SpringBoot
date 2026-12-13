package com.corleone.produto.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProdutoResumoResponse {
    private Integer id;

    private String codigo;

    private String nome;

    private String categoria;

    private BigDecimal precoVenda;

    private Boolean ativo;
}

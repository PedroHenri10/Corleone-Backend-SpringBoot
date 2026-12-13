package com.corleone.produto.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProdutoTamanhoResponse {
    private Integer id;

    private String nome;

    private BigDecimal preco;
}

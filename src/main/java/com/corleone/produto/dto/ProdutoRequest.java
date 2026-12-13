package com.corleone.produto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para cadastro e atualização de um produto.")
public class ProdutoRequest {

    @NotNull
    @Positive
    @Schema(description = "Fornecedor", example = "1")
    private Integer fornecedorId;

    @NotNull
    @Positive
    @Schema(description = "Categoria", example = "2")
    private Integer categoriaId;

    @NotBlank
    @Size(max = 30)
    @Schema(description = "Código do produto", example = "PIZ001")
    private String codigo;

    @NotBlank
    @Size(max = 150)
    @Schema(description = "Nome", example = "Pizza Calabresa")
    private String nome;

    @Size(max = 1000)
    @Schema(description = "Descrição")
    private String descricao;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    @Schema(example = "25.00")
    private BigDecimal precoCusto;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    @Schema(example = "59.90")
    private BigDecimal precoVenda;

    @DecimalMin("0.00")
    @Digits(integer = 7, fraction = 3)
    @Schema(example = "5.000")
    private BigDecimal estoqueMinimo;

    @NotEmpty
    private List<@NotNull @Valid ProdutoSaborRequest> sabores;

    @NotEmpty
    private List<@NotNull @Valid ProdutoTamanhoRequest> tamanhos;

    @Schema(description = "Opcional. No cadastro, ausente ou nulo equivale a uma lista vazia. "
            + "Na atualização, ausente ou nulo mantém os vínculos; uma lista vazia os remove.")
    private List<@NotNull @Valid ProdutoIngredienteRequest> ingredientes;
}
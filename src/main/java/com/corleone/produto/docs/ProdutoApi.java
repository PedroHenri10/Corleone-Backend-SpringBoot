package com.corleone.produto.docs;

import com.corleone.produto.dto.ProdutoFilter;
import com.corleone.produto.dto.ProdutoRequest;
import com.corleone.produto.dto.ProdutoResponse;
import com.corleone.produto.dto.ProdutoResumoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Produto", description = "Gerenciamento de produtos da Corleone.")
public interface ProdutoApi {

    @Operation(summary = "Cadastrar produto", description = "Realiza o cadastro de um novo produto.")
    @ApiResponse(responseCode = "201", description = "Produto cadastrado com sucesso.", content = @Content(schema = @Schema(implementation = ProdutoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou vínculos repetidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Categoria, fornecedor, ingrediente, sabor ou tamanho não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "409", description = "Código do produto já cadastrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Categoria, fornecedor, ingrediente, sabor ou tamanho está inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<ProdutoResponse> criar(@RequestBody(description = "Dados do produto", required = true) ProdutoRequest request);

    @Operation(summary = "Buscar produto por ID", description = "Retorna um produto pelo identificador.")
    @ApiResponse(responseCode = "200", description = "Produto encontrado.", content = @Content(schema = @Schema(implementation = ProdutoResponse.class)))
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<ProdutoResponse> buscarPorId(@Parameter(description = "ID do produto", example = "1") Integer id);

    @Operation(summary = "Listar produtos", description = "Retorna uma página de produtos. Por padrão, lista apenas ativos.")
    @ApiResponse(responseCode = "200", description = "Página de produtos listada com sucesso.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Parâmetro de consulta inválido.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<ProdutoResumoResponse>> listar(@ParameterObject ProdutoFilter filtro, @ParameterObject Pageable pageable);

    @Operation(summary = "Atualizar produto", description = "Atualiza os dados do produto. Omitir ingredientes preserva a ficha técnica; enviar uma lista vazia remove os vínculos.")
    @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso.", content = @Content(schema = @Schema(implementation = ProdutoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou vínculos repetidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto, categoria, fornecedor, ingrediente, sabor ou tamanho não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "409", description = "Código já cadastrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Categoria, fornecedor, ingrediente, sabor ou tamanho está inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<ProdutoResponse> atualizar(@Parameter(description = "ID do produto", example = "1") Integer id,
            @RequestBody(description = "Dados do produto", required = true) ProdutoRequest request);

    @Operation(summary = "Desativar produto", description = "Realiza a exclusão lógica do produto.")
    @ApiResponse(responseCode = "204", description = "Produto desativado com sucesso.", content = @Content)
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Produto já está inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Void> desativar(@Parameter(description = "ID do produto", example = "1") Integer id);
}
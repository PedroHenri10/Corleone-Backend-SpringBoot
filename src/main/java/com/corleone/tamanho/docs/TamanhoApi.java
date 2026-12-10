package com.corleone.tamanho.docs;

import com.corleone.tamanho.dto.TamanhoRequest;
import com.corleone.tamanho.dto.TamanhoFiltro;
import com.corleone.tamanho.dto.TamanhoResponse;
import com.corleone.tamanho.dto.TamanhoResumoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Tag(name = "Tamanho", description = "Gerenciamento dos tamanhos das pizzas.")
public interface TamanhoApi {

    @Operation(summary = "Cadastrar tamanho", description = "Realiza o cadastro de um novo tamanho ativo.")
    @ApiResponse(responseCode = "201", description = "Tamanho cadastrado com sucesso.", content = @Content(
                    schema = @Schema(implementation = TamanhoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "409", description = "Já existe um tamanho com esse nome.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<TamanhoResponse> criar(TamanhoRequest request);

    @Operation(summary = "Buscar tamanho por ID", description = "Retorna um tamanho pelo identificador, inclusive se estiver inativo.")
    @ApiResponse(responseCode = "200", description = "Tamanho encontrado.", content = @Content(
                    schema = @Schema(implementation = TamanhoResponse.class)))
    @ApiResponse(responseCode = "404", description = "Tamanho não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<TamanhoResponse> buscarPorId(@Parameter(description = "ID do tamanho.", example = "1") Integer id);

    @Operation(summary = "Listar tamanhos", description = "Lista tamanhos com paginação e filtros. Sem ativo, retorna somente ativos; ativo=true retorna ativos e ativo=false retorna inativos.")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso.", content = @Content(
                    schema = @Schema(implementation = Page.class)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<TamanhoResumoResponse>> listar(@ParameterObject TamanhoFiltro filtro,
                                                       @ParameterObject Pageable pageable);

    @Operation(summary = "Atualizar tamanho", description = "Atualiza nome e fator de preço de um tamanho ativo.")
    @ApiResponse(responseCode = "200", description = "Tamanho atualizado com sucesso.", content = @Content(
                    schema = @Schema(implementation = TamanhoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Tamanho não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "O tamanho informado está inativo.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "409", description = "Já existe um tamanho com esse nome.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<TamanhoResponse> atualizar(Integer id, TamanhoRequest request);

    @Operation(summary = "Desativar tamanho", description = "Realiza a desativação lógica do tamanho para preservar vínculos com produtos.")
    @ApiResponse(responseCode = "204", description = "Tamanho desativado com sucesso.")
    @ApiResponse(responseCode = "404", description = "Tamanho não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Tamanho informado já está inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Void> desativar(Integer id);
}
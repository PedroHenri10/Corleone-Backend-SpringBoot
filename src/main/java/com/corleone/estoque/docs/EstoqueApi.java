package com.corleone.estoque.docs;

import com.corleone.estoque.dto.EstoqueAtualResponse;
import com.corleone.estoque.dto.EstoqueFilter;
import com.corleone.estoque.dto.EstoqueIngredienteResponse;
import com.corleone.estoque.dto.EstoqueRequest;
import com.corleone.estoque.dto.EstoqueResponse;
import com.corleone.estoque.dto.EstoqueResumoResponse;
import com.corleone.estoque.dto.MovimentoIngredienteFilter;
import com.corleone.estoque.dto.MovimentoIngredienteRequest;
import com.corleone.estoque.dto.MovimentoIngredienteResponse;
import com.corleone.estoque.dto.MovimentoIngredienteResumoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Estoque", description = "Movimentação e saldo de produtos e ingredientes.")
public interface EstoqueApi {

    @Operation(summary = "Registrar entrada de produto", description = "Soma a quantidade ao saldo do produto. O tipo da movimentação é ENTRADA.")
    @ApiResponse(responseCode = "201", description = "Entrada registrada.",
            content = @Content(schema = @Schema(implementation = EstoqueResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Produto ou funcionário inativo, ou quantidade inválida.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<EstoqueResponse> entrada(EstoqueRequest request);

    @Operation(summary = "Registrar saída de produto", description = "Subtrai a quantidade do saldo. Falha quando o saldo é menor que a saída. O tipo é SAIDA.")
    @ApiResponse(responseCode = "201", description = "Saída registrada.",
            content = @Content(schema = @Schema(implementation = EstoqueResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou saldo insuficiente.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Produto ou funcionário inativo, ou quantidade inválida.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<EstoqueResponse> saida(EstoqueRequest request);

    @Operation(summary = "Registrar ajuste de produto", description = "Define o saldo do produto com a quantidade informada. Zero é aceito. O tipo é AJUSTE.")
    @ApiResponse(responseCode = "201", description = "Ajuste registrado.",
            content = @Content(schema = @Schema(implementation = EstoqueResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Produto ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Produto ou funcionário inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<EstoqueResponse> ajuste(EstoqueRequest request);

    @Operation(summary = "Buscar movimentação de produto")
    @ApiResponse(responseCode = "200", description = "Movimentação encontrada.",
            content = @Content(schema = @Schema(implementation = EstoqueResponse.class)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Movimentação não encontrada.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<EstoqueResponse> buscarPorId(@Parameter(description = "ID da movimentação.", example = "1") Integer id);

    @Operation(summary = "Listar movimentações de produto", description = "Lista o histórico com paginação e filtros. Sem filtro, retorna todas as movimentações. A ordenação padrão é a data mais recente.")
    @ApiResponse(responseCode = "200", description = "Página retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<EstoqueResumoResponse>> listar(@ParameterObject EstoqueFilter filter, @ParameterObject Pageable pageable);

    @Operation(summary = "Listar saldo atual de produtos", description = "Lista o saldo corrente de cada produto, com paginação.")
    @ApiResponse(responseCode = "200", description = "Página retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<EstoqueAtualResponse>> listarEstoqueAtual(@ParameterObject Pageable pageable);

    @Operation(summary = "Registrar entrada de ingrediente", description = "Soma a quantidade ao saldo do ingrediente. O tipo da movimentação é ENTRADA.")
    @ApiResponse(responseCode = "201", description = "Entrada registrada.",
            content = @Content(schema = @Schema(implementation = MovimentoIngredienteResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Ingrediente ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Ingrediente ou funcionário inativo, ou quantidade inválida.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<MovimentoIngredienteResponse> entradaIngrediente(MovimentoIngredienteRequest request);

    @Operation(summary = "Registrar saída de ingrediente", description = "Subtrai a quantidade do saldo. Falha quando o saldo é menor que a saída. O tipo é SAIDA.")
    @ApiResponse(responseCode = "201", description = "Saída registrada.",
            content = @Content(schema = @Schema(implementation = MovimentoIngredienteResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou saldo insuficiente.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Ingrediente ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Ingrediente ou funcionário inativo, ou quantidade inválida.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<MovimentoIngredienteResponse> saidaIngrediente(MovimentoIngredienteRequest request);

    @Operation(summary = "Registrar ajuste de ingrediente", description = "Define o saldo do ingrediente com a quantidade informada. Zero é aceito. O tipo é AJUSTE.")
    @ApiResponse(responseCode = "201", description = "Ajuste registrado.",
            content = @Content(schema = @Schema(implementation = MovimentoIngredienteResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Ingrediente ou funcionário não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "422", description = "Ingrediente ou funcionário inativo.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<MovimentoIngredienteResponse> ajusteIngrediente(MovimentoIngredienteRequest request);

    @Operation(summary = "Buscar movimentação de ingrediente")
    @ApiResponse(responseCode = "200", description = "Movimentação encontrada.",
            content = @Content(schema = @Schema(implementation = MovimentoIngredienteResponse.class)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Movimentação não encontrada.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<MovimentoIngredienteResponse> buscarMovimentoIngrediente(
            @Parameter(description = "ID da movimentação.", example = "1") Integer id);

    @Operation(summary = "Listar movimentações de ingrediente", description = "Lista o histórico com paginação e filtros. Sem filtro, retorna todas as movimentações. A ordenação padrão é a data mais recente.")
    @ApiResponse(responseCode = "200", description = "Página retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<MovimentoIngredienteResumoResponse>> listarMovimentosIngrediente(
            @ParameterObject MovimentoIngredienteFilter filter,
            @ParameterObject Pageable pageable);

    @Operation(summary = "Listar saldo atual de ingredientes", description = "Lista o saldo corrente de cada ingrediente, com paginação.")
    @ApiResponse(responseCode = "200", description = "Página retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<EstoqueIngredienteResponse>> listarEstoqueIngrediente(@ParameterObject Pageable pageable);
}

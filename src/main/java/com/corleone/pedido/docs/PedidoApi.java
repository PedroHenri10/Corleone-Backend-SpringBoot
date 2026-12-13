package com.corleone.pedido.docs;

import com.corleone.pedido.dto.PedidoFilter;
import com.corleone.pedido.dto.PedidoRequest;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.dto.PedidoResumoResponse;
import com.corleone.shared.enums.StatusPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

@Tag(name = "Pedidos", description = "Gerenciamento de pedidos da pizzaria.")
@ApiResponse(responseCode = "401", description = "Autenticação necessária.", content = @Content)
@ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
public interface PedidoApi {

    @Operation(
            summary = "Cadastrar pedido",
            description = "Realiza o cadastro de um novo pedido e, quando enviados, de seus itens na mesma transação.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Pedido cadastrado com sucesso.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "Dados inválidos."),
                    @ApiResponse(responseCode = "404", description = "Cliente, funcionário ou recurso relacionado não encontrado.")
            }
    )
    ResponseEntity<PedidoResponse> criar(PedidoRequest request);

    @Operation(
            summary = "Buscar pedido por ID",
            description = "Retorna os dados completos de um pedido.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Pedido encontrado.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "Pedido não encontrado.")
            }
    )
    ResponseEntity<PedidoResponse> buscarPorId(
            @Parameter(description = "ID do pedido.", example = "1")
            Integer id
    );

    @Operation(
            summary = "Listar pedidos",
            description = "Lista pedidos com paginação e filtros.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Página de pedidos retornada com sucesso."
                    )
            }
    )
    ResponseEntity<Page<PedidoResumoResponse>> listar(PedidoFilter filtro, Pageable pageable);

    @Operation(
            summary = "Atualizar pedido",
            description = "Atualiza o cabeçalho de um pedido editável. A lista de itens não substitui os itens existentes; use as rotas de itens.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Pedido atualizado.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "Pedido ou recurso relacionado não encontrado."),
                    @ApiResponse(responseCode = "422", description = "Pedido não pode ser editado.")
            }
    )
    ResponseEntity<PedidoResponse> atualizar(@Parameter(description = "ID do pedido.", example = "1") Integer id, PedidoRequest request);

    @Operation(
            summary = "Alterar status do pedido",
            description = "Usa a mesma validação e permissão das operações de cancelamento e finalização para estados terminais. As demais transições exigem permissão de edição.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Status alterado com sucesso.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "Pedido não encontrado."),
                    @ApiResponse(responseCode = "422", description = "Status inválido ou pedido não pode ser alterado.")
            }
    )
    ResponseEntity<PedidoResponse> alterarStatus(
            @Parameter(description = "ID do pedido.", example = "1")
            Integer id,
            @Parameter(description = "Novo status do pedido.", example = "EM_PREPARO")
            StatusPedido status
    );

    @Operation(
            summary = "Cancelar pedido",
            description = "Cancela um pedido que ainda pode ser cancelado.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Pedido cancelado.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "Pedido não encontrado."),
                    @ApiResponse(responseCode = "422", description = "Pedido não pode ser cancelado.")
            }
    )
    ResponseEntity<PedidoResponse> cancelar(@Parameter(description = "ID do pedido.", example = "1") Integer id);

    @Operation(
            summary = "Finalizar pedido",
            description = "Finaliza um pedido conforme as regras de negócio.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Pedido finalizado.",
                            content = @Content(
                                    schema = @Schema(implementation = PedidoResponse.class)
                            )
                    ),
                    @ApiResponse(responseCode = "404", description = "Pedido não encontrado."),
                    @ApiResponse(responseCode = "422", description = "Pedido não pode ser finalizado.")
            }
    )
    ResponseEntity<PedidoResponse> finalizar(@Parameter(description = "ID do pedido.", example = "1") Integer id);
}
package com.corleone.mesa.docs;

import com.corleone.mesa.dto.MesaFilter;
import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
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

@Tag(name = "Mesa", description = "Gerenciamento de Mesas do sistema.")
public interface MesaApi {
    @Operation(summary = "Cadastrar mesa", description = "Realiza o cadastro de uma nova mesa.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Mesa cadastrada com sucesso.", content = @Content(
                            schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "409", description = "Mesa já cadastrada.", content = @Content(schema = @Schema(hidden = true)))
            }
    )
    ResponseEntity<MesaResponse> criar(MesaRequest request);

    @Operation(
            summary = "Buscar mesa por ID",
            description = "Retorna os dados completos de uma mesa.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Mesa encontrada.", content = @Content(
                            schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada.", content = @Content(schema = @Schema(hidden = true)))
            }
    )
    ResponseEntity<MesaResponse> buscarPorId(@Parameter(description = "ID da mesa.", example = "1") Integer id);

    @Operation(
            summary = "Listar mesas",
            description = "Lista mesas com paginação e filtros. Sem o parâmetro ativo, retorna apenas mesas ativas. ativo=true lista ativas e ativo=false lista inativas."
    )
    @ApiResponse(responseCode = "200", description = "Página retornada com sucesso.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<MesaResumoResponse>> listar(@ParameterObject MesaFilter filtro, @ParameterObject Pageable pageable);

    @Operation(summary = "Atualizar mesa", description = "Atualiza os dados de uma mesa.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Mesa atualizada.", content = @Content(
                            schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Dados inválidos.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "409", description = "Já existe uma mesa com esse número.", content = @Content(schema = @Schema(hidden = true))),
                    @ApiResponse(responseCode = "422", description = "A operação não pode ser realizada porque a mesa está inativa.", content = @Content(schema = @Schema(hidden = true)))
            }
    )
    ResponseEntity<MesaResponse> atualizar(@Parameter(description = "ID da mesa.", example = "1") Integer id, MesaRequest request);

    @Operation(summary = "Desativar mesa", description = "Realiza a exclusão lógica da mesa. Só é permitida quando a mesa está LIVRE.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Mesa desativada."),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada."),
                    @ApiResponse(responseCode = "422", description = "Mesa já inativa, ocupada, reservada ou em manutenção.", content = @Content(schema = @Schema(hidden = true)))
            }
    )
    ResponseEntity<Void> desativar(@Parameter(description = "ID da mesa.", example = "1") Integer id);

    @Operation(
            summary = "Abrir mesa",
            description = "Altera o status da mesa para OCUPADA.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Mesa aberta com sucesso.",
                            content = @Content(schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada."),
                    @ApiResponse(responseCode = "422", description = "Mesa inativa ou indisponível.")
            }
    )
    ResponseEntity<MesaResponse> abrirMesa(@Parameter(description = "ID da mesa.", example = "1") Integer id);

    @Operation(summary = "Fechar mesa", description = "Altera o status da mesa para LIVRE.", responses = {
                    @ApiResponse(responseCode = "200", description = "Mesa fechada com sucesso.",
                            content = @Content(schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada."),
                    @ApiResponse(responseCode = "422", description = "Mesa não está ocupada.")
            }
    )
    ResponseEntity<MesaResponse> fecharMesa(@Parameter(description = "ID da mesa.", example = "1") Integer id);

    @Operation(summary = "Reservar mesa", description = "Altera o status da mesa para RESERVADA.", responses = {
                    @ApiResponse(responseCode = "200", description = "Mesa reservada com sucesso.",
                            content = @Content(schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada."),
                    @ApiResponse(responseCode = "422", description = "Mesa inativa ou indisponível.")
            }
    )
    ResponseEntity<MesaResponse> reservarMesa(@Parameter(description = "ID da mesa.", example = "1") Integer id);

    @Operation(summary = "Cancelar reserva", description = "Cancela a reserva da mesa, retornando seu status para LIVRE.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Reserva cancelada com sucesso.",
                            content = @Content(schema = @Schema(implementation = MesaResponse.class))),
                    @ApiResponse(responseCode = "404", description = "Mesa não encontrada."),
                    @ApiResponse(responseCode = "422", description = "Mesa não está reservada.")
            }
    )
    ResponseEntity<MesaResponse> cancelarReserva(@Parameter(description = "ID da mesa.", example = "1") Integer id);

}

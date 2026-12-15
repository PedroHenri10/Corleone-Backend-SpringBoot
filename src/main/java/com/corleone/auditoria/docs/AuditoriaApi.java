package com.corleone.auditoria.docs;

import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.dto.LogSistemaResponse;
import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.dto.LoginHistoricoResponse;
import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.dto.SessaoUsuarioResponse;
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

@Tag(name = "Auditoria", description = "Consulta de logs, logins e sessões. Tokens e senhas não são expostos.")
public interface AuditoriaApi {

    @Operation(summary = "Buscar log de auditoria")
    @ApiResponse(responseCode = "200", description = "Log encontrado.",
            content = @Content(schema = @Schema(implementation = LogSistemaResponse.class)))
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    @ApiResponse(responseCode = "404", description = "Log não encontrado.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<LogSistemaResponse> buscarLog(@Parameter(example = "1") Integer id);

    @Operation(summary = "Listar logs de auditoria", description = "Página com filtros opcionais. Ordenação padrão: data decrescente.")
    @ApiResponse(responseCode = "200", description = "Página retornada.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<LogSistemaResponse>> listarLogs(
            @ParameterObject LogSistemaFilter filtro,
            @ParameterObject Pageable pageable);

    @Operation(summary = "Listar histórico de login")
    @ApiResponse(responseCode = "200", description = "Página retornada.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<LoginHistoricoResponse>> listarLogins(
            @ParameterObject LoginHistoricoFilter filtro,
            @ParameterObject Pageable pageable);

    @Operation(summary = "Listar sessões", description = "O hash do token não é retornado.")
    @ApiResponse(responseCode = "200", description = "Página retornada.")
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content(schema = @Schema(hidden = true)))
    ResponseEntity<Page<SessaoUsuarioResponse>> listarSessoes(
            @ParameterObject SessaoUsuarioFilter filtro,
            @ParameterObject Pageable pageable);
}

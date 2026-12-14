package com.corleone.usuario.docs;

import com.corleone.usuario.dto.UsuarioFilter;
import com.corleone.usuario.dto.UsuarioRequest;
import com.corleone.usuario.dto.UsuarioResponse;
import com.corleone.usuario.dto.UsuarioResumoResponse;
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

@Tag(name = "Usuários", description = "Gerenciamento de usuários do sistema.")
public interface UsuarioApi {

    @Operation(summary = "Cadastrar usuário",
            description = "Cria um usuário associado a um funcionário ativo. A senha é obrigatória e é armazenada com hash.")
    @ApiResponse(responseCode = "201", description = "Usuário criado.",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou papéis repetidos.", content = @Content)
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Funcionário ou papel não encontrado.", content = @Content)
    @ApiResponse(responseCode = "409", description = "Login já cadastrado.", content = @Content)
    @ApiResponse(responseCode = "422", description = "Funcionário ou papel inativo.", content = @Content)
    ResponseEntity<UsuarioResponse> criar(UsuarioRequest request);

    @Operation(summary = "Atualizar usuário",
            description = "Atualiza login e funcionário. Omitir a senha preserva o hash atual. Omitir papéis preserva os vínculos; lista vazia remove todos.")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado.",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou papéis repetidos.", content = @Content)
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuário, funcionário ou papel não encontrado.", content = @Content)
    @ApiResponse(responseCode = "409", description = "Login já cadastrado.", content = @Content)
    @ApiResponse(responseCode = "422", description = "Funcionário ou papel inativo.", content = @Content)
    ResponseEntity<UsuarioResponse> atualizar(@Parameter(description = "Id do usuário") Integer id,
            UsuarioRequest request);

    @Operation(summary = "Buscar usuário", description = "Busca um usuário pelo identificador. A senha nunca é retornada.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado.",
            content = @Content(schema = @Schema(implementation = UsuarioResponse.class)))
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.", content = @Content)
    ResponseEntity<UsuarioResponse> buscarPorId(@Parameter(description = "Id do usuário") Integer id);

    @Operation(summary = "Listar usuários", description = "Retorna uma página de usuários. Por padrão, lista apenas ativos.")
    @ApiResponse(responseCode = "200", description = "Página retornada.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
    ResponseEntity<Page<UsuarioResumoResponse>> listar(@ParameterObject UsuarioFilter filtro,
            @ParameterObject Pageable pageable);

    @Operation(summary = "Desativar usuário", description = "Realiza exclusão lógica do usuário.")
    @ApiResponse(responseCode = "204", description = "Usuário desativado.", content = @Content)
    @ApiResponse(responseCode = "401", description = "Não autenticado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Sem permissão.", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado.", content = @Content)
    @ApiResponse(responseCode = "422", description = "Usuário já inativo.", content = @Content)
    ResponseEntity<Void> desativar(@Parameter(description = "Id do usuário") Integer id);
}

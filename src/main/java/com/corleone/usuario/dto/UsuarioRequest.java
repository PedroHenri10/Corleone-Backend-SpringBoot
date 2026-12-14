package com.corleone.usuario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para criação ou atualização de um usuário.")
public class UsuarioRequest {

    public interface Criacao extends Default {
    }

    @NotNull
    @Positive
    @Schema(description = "Funcionário vinculado ao usuário.", example = "1")
    private Integer funcionarioId;

    @NotBlank
    @Size(max = 80)
    @Schema(description = "Login do usuário.", example = "ana")
    private String login;

    @NotBlank(groups = Criacao.class)
    @Size(max = 72)
    @Schema(description = "Senha em texto. Obrigatória no cadastro; omitida na atualização preserva a senha atual.")
    private String senha;

    @Schema(description = "Obrigar troca de senha no primeiro acesso.", example = "true")
    private Boolean trocarSenha;

    @Schema(description = "Lista de papéis (roles).", example = "[1,2]")
    private List<@NotNull @Positive Integer> roles;
}

package com.corleone.usuario.service;

import com.corleone.funcionario.entity.Funcionario;
import com.corleone.usuario.dto.UsuarioRequest;
import com.corleone.usuario.dto.UsuarioResponse;
import com.corleone.usuario.entity.Role;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.entity.UsuarioRole;
import com.corleone.usuario.mapper.UsuarioMapper;
import com.corleone.usuario.repository.UsuarioRepository;
import com.corleone.usuario.repository.UsuarioRoleRepository;
import com.corleone.usuario.validator.UsuarioValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock UsuarioRoleRepository usuarioRoleRepository;
    @Mock UsuarioMapper mapper;
    @Mock UsuarioValidator validator;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UsuarioService service;

    private UsuarioRequest request;
    private Usuario usuario;
    private Role role;

    @BeforeEach
    void preparar() {
        request = UsuarioRequest.builder()
                .funcionarioId(1)
                .login(" ana ")
                .senha("segredo")
                .roles(List.of(2))
                .build();
        usuario = Usuario.builder().id(10).login("ana").roles(new ArrayList<>()).build();
        role = Role.builder().id(2).nome("ROLE_CAIXA").ativo(true).build();
        when(validator.validarFuncionarioAtivo(1)).thenReturn(Funcionario.builder().funId(1).funAtivo(true).build());
        lenient().when(validator.validarRoles(List.of(2))).thenReturn(List.of(role));
        lenient().when(passwordEncoder.encode("segredo")).thenReturn("hash");
        when(mapper.toResponse(any(Usuario.class))).thenAnswer(invocacao -> {
            Usuario persistido = invocacao.getArgument(0);
            return UsuarioResponse.builder()
                    .id(persistido.getId())
                    .login(persistido.getLogin())
                    .roles(persistido.getRoles() == null ? List.of()
                            : persistido.getRoles().stream().map(ur -> ur.getRole().getNome()).toList())
                    .build();
        });
    }

    @Test
    void cadastroPersistePapeisNaRespostaENaoGravaSenhaEmAberto() {
        when(mapper.toEntity(any(), any())).thenReturn(usuario);
        when(usuarioRepository.saveAndFlush(usuario)).thenReturn(usuario);
        when(usuarioRoleRepository.saveAll(anyList())).thenAnswer(invocacao -> invocacao.getArgument(0));

        UsuarioResponse resposta = service.criar(request);

        assertEquals("ana", usuario.getLogin());
        assertEquals("hash", usuario.getSenha());
        assertEquals(List.of("ROLE_CAIXA"), resposta.getRoles());
        verify(mapper).toEntity(any(), any());
        verify(usuarioRoleRepository).saveAll(anyList());
    }

    @Test
    void atualizacaoOmiteSenhaESubstituiPapeis() {
        usuario.setSenha("hash-antigo");
        usuario.setRoles(new ArrayList<>(List.of(UsuarioRole.builder().role(Role.builder().nome("ANTIGO").build()).build())));
        request.setSenha(null);
        when(validator.validarUsuario(10)).thenReturn(usuario);
        when(usuarioRoleRepository.saveAll(anyList())).thenAnswer(invocacao -> invocacao.getArgument(0));

        UsuarioResponse resposta = service.atualizar(10, request);

        assertEquals("hash-antigo", usuario.getSenha());
        assertEquals(List.of("ROLE_CAIXA"), resposta.getRoles());
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRoleRepository).deleteByUsuario(usuario);
        verify(usuarioRoleRepository).flush();
    }

    @Test
    void atualizacaoOmitePapeisPreservaVinculos() {
        usuario.setSenha("hash-antigo");
        usuario.setRoles(new ArrayList<>(List.of(UsuarioRole.builder().role(Role.builder().nome("ANTIGO").build()).build())));
        request.setSenha(null);
        request.setRoles(null);
        when(validator.validarUsuario(10)).thenReturn(usuario);

        UsuarioResponse resposta = service.atualizar(10, request);

        assertEquals(List.of("ANTIGO"), resposta.getRoles());
        verifyNoInteractions(usuarioRoleRepository);
        verify(validator, never()).validarRoles(any());
    }
}

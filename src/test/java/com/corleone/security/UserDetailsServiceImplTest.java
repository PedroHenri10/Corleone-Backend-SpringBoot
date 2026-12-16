package com.corleone.security;

import com.corleone.usuario.entity.Permissao;
import com.corleone.usuario.entity.Role;
import com.corleone.usuario.entity.RolePermissao;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.entity.UsuarioRole;
import com.corleone.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock UsuarioRepository usuarioRepository;
    @InjectMocks UserDetailsServiceImpl service;

    @Test
    void usuarioAusenteOuInativoNaoAutentica() {
        when(usuarioRepository.findByLoginAndAtivoTrue("fantasma")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("fantasma"));
    }

    @Test
    void carregaPapelAtivoESomentePermissoesAtivas() {
        Permissao visualizar = Permissao.builder().nome("AUDITORIA_VISUALIZAR").ativo(true).build();
        Permissao inativa = Permissao.builder().nome("AUDITORIA_EXCLUIR").ativo(false).build();
        Permissao semEstado = Permissao.builder().nome("AUDITORIA_NULA").ativo(null).build();
        Role papel = Role.builder()
                .nome("ROLE_AUDITOR")
                .ativo(true)
                .permissoes(List.of(
                        RolePermissao.builder().permissao(visualizar).build(),
                        RolePermissao.builder().permissao(inativa).build(),
                        RolePermissao.builder().permissao(semEstado).build()))
                .build();
        Role papelInativo = Role.builder()
                .nome("ROLE_INATIVA")
                .ativo(false)
                .permissoes(List.of(RolePermissao.builder()
                        .permissao(Permissao.builder().nome("NAO_DEVE_ENTRAR").ativo(true).build())
                        .build()))
                .build();
        Role papelSemEstado = Role.builder().nome("ROLE_NULA").ativo(null).permissoes(List.of()).build();
        Usuario usuario = Usuario.builder()
                .login("admin")
                .senha("hash-da-senha")
                .ativo(true)
                .roles(List.of(
                        UsuarioRole.builder().role(papel).build(),
                        UsuarioRole.builder().role(papelInativo).build(),
                        UsuarioRole.builder().role(papelSemEstado).build()))
                .build();
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.of(usuario));

        UserDetails detalhes = service.loadUserByUsername("admin");

        assertEquals("admin", detalhes.getUsername());
        assertEquals("hash-da-senha", detalhes.getPassword());
        assertTrue(detalhes.isEnabled());
        assertEquals(Set.of("ROLE_AUDITOR", "AUDITORIA_VISUALIZAR"), nomes(detalhes));
    }

    private static Set<String> nomes(UserDetails detalhes) {
        return detalhes.getAuthorities().stream()
                .map(autoridade -> autoridade.getAuthority())
                .collect(Collectors.toSet());
    }
}

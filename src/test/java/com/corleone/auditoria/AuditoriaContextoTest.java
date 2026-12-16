package com.corleone.auditoria;

import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuditoriaContextoTest {

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final AuditoriaContexto contexto = new AuditoriaContexto(usuarioRepository);

    @AfterEach
    void limparContextos() {
        SecurityContextHolder.clearContext();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void semAutenticacaoNaoConsultaUsuario() {
        assertNull(contexto.usuarioAutenticado());

        Authentication anonimo = mock(Authentication.class);
        when(anonimo.isAuthenticated()).thenReturn(false);
        SecurityContextHolder.getContext().setAuthentication(anonimo);

        assertNull(contexto.usuarioAutenticado());
        verify(usuarioRepository, never()).findByLogin(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void principalAnonimoNaoConsultaUsuario() {
        var autenticacao = UsernamePasswordAuthenticationToken.authenticated(
                "anonymousUser", null, AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        SecurityContextHolder.getContext().setAuthentication(autenticacao);

        assertNull(contexto.usuarioAutenticado());
        verify(usuarioRepository, never()).findByLogin(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void principalNuloNaoConsultaUsuario() {
        Authentication autenticacao = mock(Authentication.class);
        when(autenticacao.isAuthenticated()).thenReturn(true);
        when(autenticacao.getPrincipal()).thenReturn(null);
        SecurityContextHolder.getContext().setAuthentication(autenticacao);

        assertNull(contexto.usuarioAutenticado());
        verify(usuarioRepository, never()).findByLogin(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void usuarioAutenticadoEhBuscadoPeloLogin() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        when(usuarioRepository.findByLogin("admin")).thenReturn(Optional.of(usuario));
        autenticar("admin");

        assertEquals(usuario, contexto.usuarioAutenticado());
    }

    @Test
    void loginAutenticadoSemCadastroRetornaNulo() {
        when(usuarioRepository.findByLogin("fantasma")).thenReturn(Optional.empty());
        autenticar("fantasma");

        assertNull(contexto.usuarioAutenticado());
    }

    @Test
    void semRequisicaoIpENavegadorFicamNulos() {
        assertNull(contexto.ip());
        assertNull(contexto.navegador());
    }

    @Test
    void atributosQueNaoSaoDeServletNaoExpoeIpNemNavegador() {
        RequestContextHolder.setRequestAttributes(mock(RequestAttributes.class));

        assertNull(contexto.ip());
        assertNull(contexto.navegador());
    }

    @Test
    void ipENavegadorVemDaRequisicaoAtual() {
        MockHttpServletRequest requisicao = new MockHttpServletRequest();
        requisicao.setRemoteAddr("203.0.113.10");
        requisicao.addHeader("User-Agent", "Mozilla/5.0");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requisicao));

        assertEquals("203.0.113.10", contexto.ip());
        assertEquals("Mozilla/5.0", contexto.navegador());
    }

    @Test
    void navegadorEmBrancoViraNulo() {
        MockHttpServletRequest requisicao = new MockHttpServletRequest();
        requisicao.addHeader("User-Agent", "   ");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requisicao));

        assertNull(contexto.navegador());
    }

    @Test
    void navegadorECortadoEm255Caracteres() {
        MockHttpServletRequest requisicao = new MockHttpServletRequest();
        requisicao.addHeader("User-Agent", "a".repeat(255));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requisicao));
        assertEquals(255, contexto.navegador().length());

        requisicao = new MockHttpServletRequest();
        requisicao.addHeader("User-Agent", "b".repeat(256));
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(requisicao));
        assertEquals("b".repeat(255), contexto.navegador());
    }

    private void autenticar(String login) {
        var autenticacao = UsernamePasswordAuthenticationToken.authenticated(
                login, null, AuthorityUtils.createAuthorityList("AUDITORIA_VISUALIZAR"));
        SecurityContextHolder.getContext().setAuthentication(autenticacao);
    }
}

package com.corleone.security;

import com.corleone.auditoria.service.AuditoriaService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtFilterTest {

    private final JwtService jwtService = mock(JwtService.class);
    private final UserDetailsServiceImpl userDetailsService = mock(UserDetailsServiceImpl.class);
    private final AuditoriaService auditoriaService = mock(AuditoriaService.class);
    private final JwtFilter filter = new JwtFilter(jwtService, userDetailsService, auditoriaService);
    private final FilterChain chain = mock(FilterChain.class);

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semBearerSegueSemConsultarToken() throws Exception {
        MockHttpServletRequest requisicao = requisicao(null);
        requisicao.addHeader("Authorization", "Basic abc");

        filter.doFilter(requisicao(null), new MockHttpServletResponse(), chain);
        filter.doFilter(requisicao, new MockHttpServletResponse(), chain);

        verify(jwtService, never()).isTokenValid(org.mockito.ArgumentMatchers.any());
        verify(chain, org.mockito.Mockito.times(2)).doFilter(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenInvalidoNaoRevogaNemAutentica() throws Exception {
        when(jwtService.isTokenValid("ruim")).thenReturn(false);
        MockHttpServletRequest requisicao = requisicao("Bearer ruim");

        filter.doFilter(requisicao, new MockHttpServletResponse(), chain);

        verify(auditoriaService, never()).sessaoRevogada(org.mockito.ArgumentMatchers.any());
        verify(userDetailsService, never()).loadUserByUsername(org.mockito.ArgumentMatchers.any());
        verify(chain).doFilter(org.mockito.ArgumentMatchers.eq(requisicao), org.mockito.ArgumentMatchers.any());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void sessaoRevogadaNaoAutentica() throws Exception {
        when(jwtService.isTokenValid("access-de-teste")).thenReturn(true);
        when(auditoriaService.sessaoRevogada("access-de-teste")).thenReturn(true);

        filter.doFilter(requisicao("Bearer access-de-teste"), new MockHttpServletResponse(), chain);

        verify(userDetailsService, never()).loadUserByUsername(org.mockito.ArgumentMatchers.any());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void usuarioSumidoLimpaOContexto() throws Exception {
        when(jwtService.isTokenValid("access-de-teste")).thenReturn(true);
        when(auditoriaService.sessaoRevogada("access-de-teste")).thenReturn(false);
        when(jwtService.extractUsername("access-de-teste")).thenReturn("fantasma");
        when(userDetailsService.loadUserByUsername("fantasma"))
                .thenThrow(new UsernameNotFoundException("Usuário não encontrado"));
        SecurityContextHolder.getContext().setAuthentication(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.authenticated(
                        "antigo", null, List.of()));

        filter.doFilter(requisicao("Bearer access-de-teste"), new MockHttpServletResponse(), chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void tokenValidoAutenticaComAsAuthoritiesDoUsuario() throws Exception {
        User usuario = new User("admin", "hash-da-senha",
                List.of(new SimpleGrantedAuthority("AUDITORIA_VISUALIZAR")));
        when(jwtService.isTokenValid("access-de-teste")).thenReturn(true);
        when(auditoriaService.sessaoRevogada("access-de-teste")).thenReturn(false);
        when(jwtService.extractUsername("access-de-teste")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(usuario);

        filter.doFilter(requisicao("Bearer access-de-teste"), new MockHttpServletResponse(), chain);

        var autenticacao = SecurityContextHolder.getContext().getAuthentication();
        assertEquals("admin", autenticacao.getName());
        assertEquals("AUDITORIA_VISUALIZAR", autenticacao.getAuthorities().iterator().next().getAuthority());
    }

    private static MockHttpServletRequest requisicao(String authorization) {
        MockHttpServletRequest requisicao = new MockHttpServletRequest();
        if (authorization != null) {
            requisicao.addHeader("Authorization", authorization);
        }
        return requisicao;
    }
}

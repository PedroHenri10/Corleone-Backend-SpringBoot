package com.corleone.auth;

import com.corleone.auth.dto.LoginResponse;
import com.corleone.auth.dto.RefreshTokenResponse;
import com.corleone.config.SecurityConfig;
import com.corleone.exception.CredenciaisInvalidasException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.security.AuthenticationService;
import com.corleone.security.JwtFilter;
import com.corleone.security.JwtService;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@WebMvcTest(
        controllers = AuthController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, AuthControllerWebMvcTest.FiltroQueNaoLerToken.class})
class AuthControllerWebMvcTest {

    @Autowired MockMvc mvc;
    @MockitoBean AuthenticationService authenticationService;
    @MockitoBean JwtService jwtService;
    @MockitoBean UsuarioRepository usuarioRepository;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginSemCredenciaisNaoChamaOServico() throws Exception {
        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":" ","password":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='username')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='password')]").exists());

        verify(authenticationService, never()).login(any());
    }

    @Test
    void loginValidoDevolveOEnvelopeComOsDoisTokens() throws Exception {
        when(authenticationService.login(any())).thenReturn(LoginResponse.builder()
                .token("access-de-teste")
                .refreshToken("refresh-de-teste")
                .build());

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"segredo"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login realizado com sucesso"))
                .andExpect(jsonPath("$.data.token").value("access-de-teste"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-de-teste"))
                .andExpect(jsonPath("$.data.senha").doesNotExist());

        var pedido = org.mockito.ArgumentCaptor.forClass(com.corleone.auth.dto.LoginRequest.class);
        verify(authenticationService).login(pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals("admin", pedido.getValue().getUsername());
        org.junit.jupiter.api.Assertions.assertEquals("segredo", pedido.getValue().getPassword());
    }

    @Test
    void credencialRecusadaUsaOErroDoProjeto() throws Exception {
        when(authenticationService.login(any()))
                .thenThrow(new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS));

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"errada"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CREDENCIAIS_INVALIDAS.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.CREDENCIAIS_INVALIDAS.getErrorMessage()));
    }

    @Test
    void falhaInesperadaNoLoginNaoDevolveDetalheInterno() throws Exception {
        when(authenticationService.login(any())).thenThrow(new IllegalStateException("falha interna de autenticacao"));

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"admin","password":"segredo"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de autenticacao"))));
    }

    @Test
    void euSemAutenticacaoRespondeNaoAutenticado() throws Exception {
        mvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Usuário não autenticado"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(usuarioRepository, never()).findByLoginAndAtivoTrue(any());
    }

    @Test
    void euDevolveIdELoginSemSenha() throws Exception {
        when(usuarioRepository.findByLoginAndAtivoTrue("admin"))
                .thenReturn(Optional.of(Usuario.builder().id(4).login("admin").senha("hash-da-senha").ativo(true).build()));

        mvc.perform(get("/auth/me").with(user("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(4))
                .andExpect(jsonPath("$.data.login").value("admin"))
                .andExpect(jsonPath("$.data.senha").doesNotExist());
    }

    @Test
    void euNaoEncontraUsuarioAtivo() throws Exception {
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.empty());

        mvc.perform(get("/auth/me").with(user("admin")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.USUARIO_NAO_ENCONTRADO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.USUARIO_NAO_ENCONTRADO.getErrorMessage()));
    }

    @Test
    void refreshSemTokenNaoConsultaOJwt() throws Exception {
        mvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[0].campo").value("token"))
                .andExpect(jsonPath("$.detalhes[0].mensagem").value("O refresh token é obrigatório."));

        verify(jwtService, never()).isRefreshTokenValid(any());
    }

    @Test
    void refreshRecusadoQuandoOTokenNaoEDeRenovacao() throws Exception {
        when(jwtService.isRefreshTokenValid("access-de-teste")).thenReturn(false);

        mvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"access-de-teste"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CREDENCIAIS_INVALIDAS.getErrorCode()));

        verify(jwtService, never()).extractUsername(any());
        verify(jwtService, never()).generateAccessToken(any());
    }

    @Test
    void refreshComAssinaturaInvalidaNaoEmiteToken() throws Exception {
        when(jwtService.isRefreshTokenValid("refresh-de-teste")).thenReturn(true);
        when(jwtService.extractUsername("refresh-de-teste")).thenThrow(new JWTVerificationException("assinatura"));

        mvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"refresh-de-teste"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CREDENCIAIS_INVALIDAS.getErrorCode()));

        verify(jwtService, never()).generateAccessToken(any());
    }

    @Test
    void refreshDeUsuarioInativoNaoEmiteToken() throws Exception {
        when(jwtService.isRefreshTokenValid("refresh-de-teste")).thenReturn(true);
        when(jwtService.extractUsername("refresh-de-teste")).thenReturn("inativo");
        when(usuarioRepository.findByLoginAndAtivoTrue("inativo")).thenReturn(Optional.empty());

        mvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"refresh-de-teste"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CREDENCIAIS_INVALIDAS.getErrorCode()));

        verify(jwtService, never()).generateAccessToken(any());
    }

    @Test
    void refreshValidoEmiteNovoAccessToken() throws Exception {
        when(jwtService.isRefreshTokenValid("refresh-de-teste")).thenReturn(true);
        when(jwtService.extractUsername("refresh-de-teste")).thenReturn("admin");
        when(usuarioRepository.findByLoginAndAtivoTrue("admin"))
                .thenReturn(Optional.of(Usuario.builder().id(4).login("admin").ativo(true).build()));
        when(jwtService.generateAccessToken("admin")).thenReturn("access-novo");

        mvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"token":"refresh-de-teste"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Token renovado com sucesso"))
                .andExpect(jsonPath("$.data.token").value("access-novo"))
                .andExpect(jsonPath("$.data.refreshToken").doesNotExist());
    }

    @Test
    void logoutSemAutenticacaoNaoEncerraSessao() throws Exception {
        mvc.perform(post("/auth/logout"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(""));

        verify(authenticationService, never()).logout(any(), any());
    }

    @Test
    void logoutEncerraASessaoDoBearer() throws Exception {
        Usuario usuario = Usuario.builder().id(4).login("admin").ativo(true).build();
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.of(usuario));

        mvc.perform(post("/auth/logout")
                        .with(user("admin"))
                        .header("Authorization", "Bearer access-de-teste"))
                .andExpect(status().isNoContent());

        verify(authenticationService).logout(usuario, "access-de-teste");
    }

    @Test
    void logoutSemBearerAindaRegistraOUsuario() throws Exception {
        Usuario usuario = Usuario.builder().id(4).login("admin").ativo(true).build();
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.of(usuario));

        mvc.perform(post("/auth/logout").with(user("admin")))
                .andExpect(status().isNoContent());

        verify(authenticationService).logout(usuario, null);
    }

    @Test
    void logoutNaoEncontraUsuarioAtivo() throws Exception {
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.empty());

        mvc.perform(post("/auth/logout").with(user("admin")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.USUARIO_NAO_ENCONTRADO.getErrorCode()));

        verify(authenticationService, never()).logout(any(), any());
    }

    @TestConfiguration
    @EnableMethodSecurity(proxyTargetClass = true)
    static class FiltroQueNaoLerToken {
        @Bean
        JwtFilter jwtFilter() {
            return new JwtFilter(null, null, null) {
                @Override
                protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                                 FilterChain chain) throws ServletException, IOException {
                    chain.doFilter(request, response);
                }
            };
        }
    }
}

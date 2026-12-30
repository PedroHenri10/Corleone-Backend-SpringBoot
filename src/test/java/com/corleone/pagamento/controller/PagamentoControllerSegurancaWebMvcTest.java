package com.corleone.pagamento.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.service.PagamentoService;
import com.corleone.security.JwtFilter;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = PagamentoController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, PagamentoControllerSegurancaWebMvcTest.FiltroQueNaoLerToken.class})
class PagamentoControllerSegurancaWebMvcTest {

    private static final String BASE = "/v1/api/pagamentos";

    @Autowired MockMvc mvc;
    @MockitoBean PagamentoService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch(BASE + "/1/ativar")).andExpect(status().isUnauthorized());

        verify(service, never()).listar(any(), any());
        verify(service, never()).criar(any());
    }

    @Test
    void cadaOperacaoExigeAPermissaoCorrespondente() throws Exception {
        mvc.perform(post(BASE).with(autoridade("PAGAMENTO_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/1").with(autoridade("PAGAMENTO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(patch(BASE + "/1/desativar").with(autoridade("PAGAMENTO_CRIAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("PAGAMENTO_EDITAR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar(any(), any());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Pix","requerTroco":false}
                """;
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

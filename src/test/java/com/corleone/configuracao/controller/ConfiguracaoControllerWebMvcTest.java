package com.corleone.configuracao.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.configuracao.dto.ConfiguracaoRequest;
import com.corleone.configuracao.dto.ConfiguracaoResponse;
import com.corleone.configuracao.dto.ConfiguracaoResumoResponse;
import com.corleone.configuracao.service.ConfiguracaoService;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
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
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ConfiguracaoController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, ConfiguracaoControllerWebMvcTest.FiltroQueNaoLerToken.class})
class ConfiguracaoControllerWebMvcTest {

    private static final String BASE = "/v1/api/configuracoes";

    @Autowired MockMvc mvc;
    @MockitoBean ConfiguracaoService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/4")).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE + "/chave/TAXA")).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(put(BASE + "/4").contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(BASE + "/4")).andExpect(status().isUnauthorized());

        verify(service, never()).listar();
        verify(service, never()).criar(any());
    }

    @Test
    void cadaOperacaoExigeAPermissaoCorrespondente() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CONFIGURACAO_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/4").with(autoridade("CONFIGURACAO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/4").with(autoridade("CONFIGURACAO_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("CONFIGURACAO_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).excluir(any());
        verify(service, never()).listar();
    }

    @Test
    void criarDevolveConfiguracao() throws Exception {
        when(service.criar(any())).thenReturn(ConfiguracaoResponse.builder()
                .id(4).chave("TAXA").valor("5.00").descricao("Taxa").build());

        mvc.perform(post(BASE).with(autoridade("CONFIGURACAO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.chave").value("TAXA"));
    }

    @Test
    void validacaoRejeitaChaveValorEDescricaoSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CONFIGURACAO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"chave\":\" \",\"valor\":\"\",\"descricao\":\"" + "a".repeat(256) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='chave')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='valor')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='descricao')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void chaveDuplicadaRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.CONFIGURACAO_JA_CADASTRADA));

        mvc.perform(post(BASE).with(autoridade("CONFIGURACAO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CONFIGURACAO_JA_CADASTRADA.getErrorCode()));
    }

    @Test
    void buscarPorIdPorChaveInexistenteEIdInvalido() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.CONFIGURACAO_NAO_ENCONTRADA));
        when(service.buscarPorChave("TAXA")).thenThrow(new ResourceNotFoundException(ErrorEnum.CONFIGURACAO_NAO_ENCONTRADA));

        mvc.perform(get(BASE + "/4").with(autoridade("CONFIGURACAO_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CONFIGURACAO_NAO_ENCONTRADA.getErrorCode()));
        mvc.perform(get(BASE + "/chave/TAXA").with(autoridade("CONFIGURACAO_VISUALIZAR")))
                .andExpect(status().isNotFound());
        mvc.perform(get(BASE + "/abc").with(autoridade("CONFIGURACAO_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void listarAtualizarEExcluirUsamOsDadosDaRota() throws Exception {
        when(service.listar()).thenReturn(List.of(ConfiguracaoResumoResponse.builder()
                .id(4).chave("TAXA").valor("5.00").build()));
        when(service.atualizar(eq(4), any())).thenReturn(ConfiguracaoResponse.builder()
                .id(4).chave("FRETE").valor("7.00").build());

        mvc.perform(get(BASE).with(autoridade("CONFIGURACAO_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].chave").value("TAXA"));
        mvc.perform(put(BASE + "/4").with(autoridade("CONFIGURACAO_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chave").value("FRETE"));
        mvc.perform(delete(BASE + "/4").with(autoridade("CONFIGURACAO_EXCLUIR")))
                .andExpect(status().isNoContent());

        verify(service).atualizar(eq(4), any(ConfiguracaoRequest.class));
        verify(service).excluir(4);
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de configuracao"));

        mvc.perform(get(BASE + "/1").with(autoridade("CONFIGURACAO_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de configuracao"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"chave":"TAXA","valor":"5.00","descricao":"Taxa de entrega"}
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

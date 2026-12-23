package com.corleone.estoque.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.estoque.dto.*;
import com.corleone.estoque.service.EstoqueService;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

@WebMvcTest(
        controllers = EstoqueController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, EstoqueControllerWebMvcTest.FiltroQueNaoLerToken.class})
class EstoqueControllerWebMvcTest {

    private static final String BASE = "/v1/api/estoques";

    @Autowired MockMvc mvc;
    @MockitoBean EstoqueService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaRotasDeEstoque() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE + "/entrada").contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido())).andExpect(status().isUnauthorized());
        verify(service, never()).listar(any(), any());
        verify(service, never()).entrada(any());
    }

    @Test
    void visualizarNaoPodeMovimentar() throws Exception {
        mvc.perform(post(BASE + "/entrada").with(visualizar())
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(get(BASE).with(movimentar())).andExpect(status().isForbidden());
    }

    @Test
    void entradaValidaRetorna201() throws Exception {
        when(service.entrada(any())).thenReturn(EstoqueResponse.builder()
                .id(8).produtoId(1).produto("Pizza").tipo(com.corleone.shared.enums.TipoMovimentacao.ENTRADA)
                .quantidade(new BigDecimal("3.000")).build());

        mvc.perform(post(BASE + "/entrada").with(movimentar())
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.produto").value("Pizza"))
                .andExpect(jsonPath("$.tipo").value("ENTRADA"));
    }

    @Test
    void validacaoRejeitaCamposObrigatoriosQuantidadeEValoresInvalidos() throws Exception {
        mvc.perform(post(BASE + "/entrada").with(movimentar())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"produtoId":0,"funcionarioId":0,"quantidade":-1,"valorUnitario":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
        verify(service, never()).entrada(any());
    }

    @Test
    void consultaEListagensEncaminhamParaServico() throws Exception {
        when(service.buscarPorId(8)).thenReturn(EstoqueResponse.builder().id(8).build());
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                EstoqueResumoResponse.builder().id(8).produto("Pizza").build())));
        when(service.listarEstoqueAtual(any())).thenReturn(new PageImpl<>(List.of(
                EstoqueAtualResponse.builder().produtoId(1).produto("Pizza").build())));

        mvc.perform(get(BASE + "/8").with(visualizar()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(8));
        mvc.perform(get(BASE).with(visualizar()).param("produtoId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].produto").value("Pizza"));
        mvc.perform(get(BASE + "/atual").with(visualizar()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].produtoId").value(1));

        verify(service).buscarPorId(8);
        verify(service).listar(any(), any());
        verify(service).listarEstoqueAtual(any());
    }

    @Test
    void movimentacoesDeIngredienteRetornam201() throws Exception {
        when(service.entradaIngrediente(any())).thenReturn(MovimentoIngredienteResponse.builder()
                .id(3).ingredienteId(4).ingrediente("Queijo").build());

        mvc.perform(post(BASE + "/ingredientes/entrada").with(movimentar())
                        .contentType(MediaType.APPLICATION_JSON).content(jsonIngredienteValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ingrediente").value("Queijo"));

        verify(service).entradaIngrediente(any());
    }

    @Test
    void erroDeDominioEIdInvalidoSaoConvertidos() throws Exception {
        when(service.saida(any())).thenThrow(new BusinessException(ErrorEnum.ESTOQUE_INSUFICIENTE));
        when(service.buscarPorId(99)).thenThrow(new ResourceNotFoundException(ErrorEnum.ESTOQUE_NAO_ENCONTRADO));

        mvc.perform(post(BASE + "/saida").with(movimentar())
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ESTOQUE_INSUFICIENTE.getErrorCode()));
        mvc.perform(get(BASE + "/99").with(visualizar()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ESTOQUE_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(visualizar()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void erroInternoNaoExibeDetalhes() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna"));

        mvc.perform(get(BASE + "/1").with(visualizar()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("falha interna"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor visualizar() {
        return user("consulta").authorities(new SimpleGrantedAuthority("ESTOQUE_VISUALIZAR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor movimentar() {
        return user("estoquista").authorities(new SimpleGrantedAuthority("ESTOQUE_MOVIMENTAR"));
    }

    private static String jsonValido() {
        return """
                {"produtoId":1,"funcionarioId":2,"quantidade":3.000,"valorUnitario":5.00}
                """;
    }

    private static String jsonIngredienteValido() {
        return """
                {"ingredienteId":4,"funcionarioId":2,"quantidade":3.000,"valorUnitario":2.00}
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

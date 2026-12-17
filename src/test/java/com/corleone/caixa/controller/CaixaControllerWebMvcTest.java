package com.corleone.caixa.controller;

import com.corleone.caixa.dto.CaixaFilter;
import com.corleone.caixa.dto.CaixaResponse;
import com.corleone.caixa.dto.CaixaResumoResponse;
import com.corleone.caixa.service.CaixaService;
import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.security.JwtFilter;
import com.corleone.shared.enums.StatusCaixa;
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
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CaixaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, CaixaControllerWebMvcTest.FiltroQueNaoLerToken.class})
class CaixaControllerWebMvcTest {

    private static final String BASE = "/v1/api/caixa";

    @Autowired MockMvc mvc;
    @MockitoBean CaixaService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/abertos")).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE + "/1")).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(patch(BASE + "/1/fechar").param("valorFechamento", "10.00"))
                .andExpect(status().isUnauthorized());

        verify(service, never()).abrir(any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void cadaOperacaoExigeAPermissaoCorrespondente() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CAIXA_VISUALIZAR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(patch(BASE + "/1/fechar").with(autoridade("CAIXA_ABRIR")).param("valorFechamento", "10.00"))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("CAIXA_FECHAR")))
                .andExpect(status().isForbidden());

        verify(service, never()).abrir(any());
        verify(service, never()).fechar(any(), any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void abrirDevolveCaixaCriado() throws Exception {
        when(service.abrir(any())).thenReturn(CaixaResponse.builder()
                .id(1).funcionarioId(10).funcionario("Ana").valorAbertura(new BigDecimal("150.00"))
                .status(StatusCaixa.ABERTO).build());

        mvc.perform(post(BASE).with(autoridade("CAIXA_ABRIR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.funcionario").value("Ana"))
                .andExpect(jsonPath("$.status").value("ABERTO"));
    }

    @Test
    void aberturaRejeitaValorNegativoEObservacaoLongaSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CAIXA_ABRIR")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"valorAbertura":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='funcionarioId')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='valorAbertura')]").exists());

        mvc.perform(post(BASE).with(autoridade("CAIXA_ABRIR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"funcionarioId\":10,\"valorAbertura\":0.00,\"observacao\":\"" + "a".repeat(256) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='observacao')]").exists());

        verify(service, never()).abrir(any());
    }

    @Test
    void funcionarioComCaixaAbertoRespondeConflito() throws Exception {
        when(service.abrir(any())).thenThrow(new BusinessException(ErrorEnum.CAIXA_JA_ABERTO));

        mvc.perform(post(BASE).with(autoridade("CAIXA_ABRIR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CAIXA_JA_ABERTO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.CAIXA_JA_ABERTO.getErrorMessage()));
    }

    @Test
    void fecharEnviaOValorContadoERecusaCaixaQueNaoEstaAberto() throws Exception {
        when(service.fechar(eq(1), eq(new BigDecimal("130.00")))).thenReturn(CaixaResponse.builder()
                .id(1).status(StatusCaixa.FECHADO).diferenca(new BigDecimal("5.00")).build());

        mvc.perform(patch(BASE + "/1/fechar").with(autoridade("CAIXA_FECHAR")).param("valorFechamento", "130.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"))
                .andExpect(jsonPath("$.diferenca").value(5.00));

        mvc.perform(patch(BASE + "/1/fechar").with(autoridade("CAIXA_FECHAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));

        when(service.fechar(eq(2), any())).thenThrow(new BusinessException(ErrorEnum.CAIXA_NAO_ABERTO));
        mvc.perform(patch(BASE + "/2/fechar").with(autoridade("CAIXA_FECHAR")).param("valorFechamento", "10.00"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CAIXA_NAO_ABERTO.getErrorCode()));

        verify(service).fechar(1, new BigDecimal("130.00"));
        verify(service, never()).fechar(eq(1), eq(null));
    }

    @Test
    void buscarInexistenteEListarFiltros() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.CAIXA_NAO_ENCONTRADO));
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                CaixaResumoResponse.builder().id(1).funcionario("Ana").status(StatusCaixa.ABERTO).build())));
        when(service.listarAbertos()).thenReturn(List.of(
                CaixaResumoResponse.builder().id(1).status(StatusCaixa.ABERTO).build()));

        mvc.perform(get(BASE + "/9").with(autoridade("CAIXA_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CAIXA_NAO_ENCONTRADO.getErrorCode()));

        mvc.perform(get(BASE + "/abc").with(autoridade("CAIXA_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));

        mvc.perform(get(BASE).with(autoridade("CAIXA_VISUALIZAR"))
                        .param("funcionarioId", "10")
                        .param("status", "FECHADO")
                        .param("dataInicial", "2026-09-01")
                        .param("dataFinal", "2026-09-30")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].funcionario").value("Ana"));

        mvc.perform(get(BASE + "/abertos").with(autoridade("CAIXA_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ABERTO"));

        var filtro = org.mockito.ArgumentCaptor.forClass(CaixaFilter.class);
        verify(service).listar(filtro.capture(), isNull());
        org.junit.jupiter.api.Assertions.assertEquals(10, filtro.getValue().getFuncionarioId());
        org.junit.jupiter.api.Assertions.assertEquals(StatusCaixa.FECHADO, filtro.getValue().getStatus());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 9, 1), filtro.getValue().getDataInicial());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 9, 30), filtro.getValue().getDataFinal());
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de caixa"));

        mvc.perform(get(BASE + "/1").with(autoridade("CAIXA_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de caixa"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"funcionarioId":10,"valorAbertura":150.00,"observacao":"Turno da noite"}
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

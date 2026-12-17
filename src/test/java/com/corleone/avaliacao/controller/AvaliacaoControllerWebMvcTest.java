package com.corleone.avaliacao.controller;

import com.corleone.avaliacao.dto.AvaliacaoFilter;
import com.corleone.avaliacao.dto.AvaliacaoRequest;
import com.corleone.avaliacao.dto.AvaliacaoResponse;
import com.corleone.avaliacao.dto.AvaliacaoResumoResponse;
import com.corleone.avaliacao.service.AvaliacaoService;
import com.corleone.config.SecurityConfig;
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
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
        controllers = AvaliacaoController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, AvaliacaoControllerWebMvcTest.FiltroQueNaoLerToken.class})
class AvaliacaoControllerWebMvcTest {

    private static final String BASE = "/v1/api/avaliacoes";

    @Autowired MockMvc mvc;
    @MockitoBean AvaliacaoService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/1")).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(BASE + "/1")).andExpect(status().isUnauthorized());

        verify(service, never()).listar(any(), any());
        verify(service, never()).criar(any());
    }

    @Test
    void visualizarNaoModera() throws Exception {
        mvc.perform(post(BASE).with(visualizar()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/1").with(visualizar()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/1").with(visualizar()))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).excluir(any());
    }

    @Test
    void moderarNaoListaNemBusca() throws Exception {
        mvc.perform(get(BASE).with(moderar())).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(get(BASE + "/1").with(moderar())).andExpect(status().isForbidden());

        verify(service, never()).listar(any(), any());
        verify(service, never()).buscarPorId(any());
    }

    @Test
    void criarDevolveAvaliacaoCriada() throws Exception {
        when(service.criar(any())).thenReturn(AvaliacaoResponse.builder()
                .id(9).pedidoId(10).clienteId(5).cliente("Ana").nota(5).comentario("Boa")
                .dataCriacao(LocalDateTime.of(2026, 8, 4, 20, 30)).build());

        mvc.perform(post(BASE).with(moderar()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.pedidoId").value(10))
                .andExpect(jsonPath("$.cliente").value("Ana"))
                .andExpect(jsonPath("$.nota").value(5));
    }

    @Test
    void cadastroRejeitaNotaECamposObrigatoriosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(moderar()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pedidoId":10,"clienteId":5,"nota":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nota')]").exists());

        mvc.perform(post(BASE).with(moderar()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='pedidoId')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='clienteId')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nota')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void pedidoJaAvaliadoRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.PEDIDO_JA_AVALIADO));

        mvc.perform(post(BASE).with(moderar()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.PEDIDO_JA_AVALIADO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.PEDIDO_JA_AVALIADO.getErrorMessage()));
    }

    @Test
    void buscarInexistenteEIdentificadorInvalido() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.AVALIACAO_NAO_ENCONTRADA));

        mvc.perform(get(BASE + "/9").with(visualizar()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.AVALIACAO_NAO_ENCONTRADA.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.AVALIACAO_NAO_ENCONTRADA.getErrorMessage()));

        mvc.perform(get(BASE + "/abc").with(visualizar()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));

        verify(service, never()).buscarPorId(null);
    }

    @Test
    void listarEncaminhaFiltros() throws Exception {
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                AvaliacaoResumoResponse.builder().id(1).cliente("Ana").nota(5).build())));

        mvc.perform(get(BASE).with(visualizar())
                        .param("clienteId", "5")
                        .param("pedidoId", "10")
                        .param("nota", "5")
                        .param("dataInicial", "2026-08-01")
                        .param("dataFinal", "2026-08-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].cliente").value("Ana"))
                .andExpect(jsonPath("$.content[0].pedidoId").doesNotExist());

        var filtro = org.mockito.ArgumentCaptor.forClass(AvaliacaoFilter.class);
        verify(service).listar(filtro.capture(), any(Pageable.class));
        org.junit.jupiter.api.Assertions.assertEquals(5, filtro.getValue().getClienteId());
        org.junit.jupiter.api.Assertions.assertEquals(10, filtro.getValue().getPedidoId());
        org.junit.jupiter.api.Assertions.assertEquals(5, filtro.getValue().getNota());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 8, 1), filtro.getValue().getDataInicial());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 8, 31), filtro.getValue().getDataFinal());
    }

    @Test
    void atualizarEExcluirUsamOIdDaRota() throws Exception {
        when(service.atualizar(eq(9), any())).thenReturn(AvaliacaoResponse.builder().id(9).nota(4).build());

        mvc.perform(put(BASE + "/9").with(moderar()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pedidoId":10,"clienteId":5,"nota":4,"comentario":"Ok"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nota").value(4));

        mvc.perform(delete(BASE + "/9").with(moderar())).andExpect(status().isNoContent());

        var pedido = org.mockito.ArgumentCaptor.forClass(AvaliacaoRequest.class);
        verify(service).atualizar(eq(9), pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals(4, pedido.getValue().getNota());
        verify(service).excluir(9);
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de avaliacao"));

        mvc.perform(get(BASE + "/1").with(visualizar()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de avaliacao"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor visualizar() {
        return user("consulta").authorities(new SimpleGrantedAuthority("AVALIACAO_VISUALIZAR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor moderar() {
        return user("moderador").authorities(new SimpleGrantedAuthority("AVALIACAO_MODERAR"));
    }

    private static String jsonValido() {
        return """
                {"pedidoId":10,"clienteId":5,"nota":5,"comentario":"Boa"}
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

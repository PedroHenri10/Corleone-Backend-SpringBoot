package com.corleone.caixa.controller;

import com.corleone.caixa.dto.LancamentoCaixaFilter;
import com.corleone.caixa.dto.LancamentoCaixaResponse;
import com.corleone.caixa.dto.LancamentoCaixaResumoResponse;
import com.corleone.caixa.service.LancamentoCaixaService;
import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.security.JwtFilter;
import com.corleone.shared.enums.TipoLancamentoCaixa;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = LancamentoCaixaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, LancamentoCaixaControllerWebMvcTest.FiltroQueNaoLerToken.class})
class LancamentoCaixaControllerWebMvcTest {

    private static final String BASE = "/v1/api/lancamento";

    @Autowired MockMvc mvc;
    @MockitoBean LancamentoCaixaService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/7")).andExpect(status().isUnauthorized());
        mvc.perform(get(BASE + "/caixa/1")).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());

        verify(service, never()).criar(any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void visualizarCaixaNaoLanca() throws Exception {
        mvc.perform(post(BASE).with(user("consulta").authorities(new SimpleGrantedAuthority("CAIXA_VISUALIZAR")))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(get(BASE).with(user("consulta").authorities(new SimpleGrantedAuthority("CAIXA_ABRIR"))))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void criarDevolveOLancamento() throws Exception {
        when(service.criar(any())).thenReturn(LancamentoCaixaResponse.builder()
                .id(7).caixaId(1).tipo(TipoLancamentoCaixa.SANGRIA).valor(new BigDecimal("50.00"))
                .pagamento("Dinheiro").build());

        mvc.perform(post(BASE).with(lancamento()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.tipo").value("SANGRIA"))
                .andExpect(jsonPath("$.pagamento").value("Dinheiro"));
    }

    @Test
    void cadastroRejeitaValorZeroETipoAusenteSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(lancamento()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"caixaId":1,"funcionarioId":10,"valor":0.00}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='tipo')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='valor')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void caixaFechadoRespondeQueNaoEstaAberto() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.CAIXA_NAO_ABERTO));

        mvc.perform(post(BASE).with(lancamento()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CAIXA_NAO_ABERTO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.CAIXA_NAO_ABERTO.getErrorMessage()));
    }

    @Test
    void buscarInexistenteListarFiltrosEListarPorCaixa() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.LANCAMENTO_CAIXA_NAO_ENCONTRADO));
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                LancamentoCaixaResumoResponse.builder().id(7).tipo(TipoLancamentoCaixa.ENTRADA).build())));
        when(service.listarPorCaixa(1)).thenReturn(List.of(
                LancamentoCaixaResumoResponse.builder().id(7).caixaId(1).tipo(TipoLancamentoCaixa.SANGRIA).build()));

        mvc.perform(get(BASE + "/9").with(lancamento()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.LANCAMENTO_CAIXA_NAO_ENCONTRADO.getErrorCode()));

        mvc.perform(get(BASE).with(lancamento())
                        .param("caixaId", "1")
                        .param("funcionarioId", "10")
                        .param("pedidoId", "25")
                        .param("pagamentoId", "2")
                        .param("tipo", "ENTRADA")
                        .param("dataInicial", "2026-09-01")
                        .param("dataFinal", "2026-09-30")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("ENTRADA"));

        mvc.perform(get(BASE + "/caixa/1").with(lancamento()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].caixaId").value(1));

        var filtro = org.mockito.ArgumentCaptor.forClass(LancamentoCaixaFilter.class);
        verify(service).listar(filtro.capture(), isNull());
        org.junit.jupiter.api.Assertions.assertEquals(1, filtro.getValue().getCaixaId());
        org.junit.jupiter.api.Assertions.assertEquals(10, filtro.getValue().getFuncionarioId());
        org.junit.jupiter.api.Assertions.assertEquals(25, filtro.getValue().getPedidoId());
        org.junit.jupiter.api.Assertions.assertEquals(2, filtro.getValue().getPagamentoId());
        org.junit.jupiter.api.Assertions.assertEquals(TipoLancamentoCaixa.ENTRADA, filtro.getValue().getTipo());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 9, 1), filtro.getValue().getDataInicial());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDate.of(2026, 9, 30), filtro.getValue().getDataFinal());
        verify(service).listarPorCaixa(1);
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de lancamento"));

        mvc.perform(get(BASE + "/1").with(lancamento()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de lancamento"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor lancamento() {
        return user("caixa").authorities(new SimpleGrantedAuthority("CAIXA_LANCAMENTO"));
    }

    private static String jsonValido() {
        return """
                {"caixaId":1,"funcionarioId":10,"pedidoId":25,"pagamentoId":2,"tipo":"SANGRIA","valor":50.00,"descricao":"Sangria"}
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

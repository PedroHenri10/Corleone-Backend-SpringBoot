package com.corleone.auditoria.controller;

import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.dto.LogSistemaResponse;
import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.dto.LoginHistoricoResponse;
import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.dto.SessaoUsuarioResponse;
import com.corleone.auditoria.service.AuditoriaService;
import com.corleone.config.SecurityConfig;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.security.JwtFilter;
import com.corleone.shared.enums.AcaoLog;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@WebMvcTest(
        controllers = AuditoriaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, AuditoriaControllerWebMvcTest.FiltroQueNaoLerToken.class})
class AuditoriaControllerWebMvcTest {

    private static final String BASE = "/v1/api/auditoria";

    @Autowired MockMvc mvc;
    @MockitoBean AuditoriaService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @ValueSource(strings = {BASE + "/logs", BASE + "/logs/1", BASE + "/logins", BASE + "/sessoes"})
    void semAutenticacaoNegaAcessoComOErroDoProjeto(String url) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.NAO_AUTENTICADO.getErrorMessage()));

        verify(service, never()).buscarLog(any());
        verify(service, never()).listarLogs(any(), any());
        verify(service, never()).listarLogins(any(), any());
        verify(service, never()).listarSessoes(any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {BASE + "/logs", BASE + "/logs/1", BASE + "/logins", BASE + "/sessoes"})
    void outraPermissaoDoSistemaNaoAutorizaAuditoria(String url) throws Exception {
        mvc.perform(get(url).with(user("caixa").authorities(new SimpleGrantedAuthority("DASHBOARD_VISUALIZAR"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));

        verify(service, never()).buscarLog(any());
        verify(service, never()).listarLogs(any(), any());
        verify(service, never()).listarLogins(any(), any());
        verify(service, never()).listarSessoes(any(), any());
    }

    @Test
    void buscarLogRetornaORegistroSemToken() throws Exception {
        when(service.buscarLog(8)).thenReturn(LogSistemaResponse.builder()
                .id(8)
                .usuarioId(3)
                .nomeUsuario("admin")
                .tabela("mesa")
                .acao(AcaoLog.UPDATE)
                .registroId(10)
                .descricao("Mesa atualizada")
                .ip("203.0.113.10")
                .valorAntigo("{\"nome\":\"A\"}")
                .valorNovo("{\"nome\":\"B\"}")
                .data(LocalDateTime.of(2026, 3, 15, 14, 30))
                .build());

        mvc.perform(get(BASE + "/logs/8").with(auditor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.usuarioId").value(3))
                .andExpect(jsonPath("$.acao").value("UPDATE"))
                .andExpect(jsonPath("$.tabela").value("mesa"))
                .andExpect(jsonPath("$.registroId").value(10))
                .andExpect(jsonPath("$.descricao").value("Mesa atualizada"))
                .andExpect(jsonPath("$.token").doesNotExist())
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void buscarLogInexistenteUsaOErroDeAuditoria() throws Exception {
        when(service.buscarLog(99)).thenThrow(new ResourceNotFoundException(ErrorEnum.AUDITORIA_NAO_ENCONTRADA));

        mvc.perform(get(BASE + "/logs/99").with(auditor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.AUDITORIA_NAO_ENCONTRADA.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.AUDITORIA_NAO_ENCONTRADA.getErrorMessage()));
    }

    @Test
    void identificadorInvalidoNaoChamaOServico() throws Exception {
        mvc.perform(get(BASE + "/logs/abc").with(auditor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.REQUEST_INVALIDO.getErrorMessage()));

        verify(service, never()).buscarLog(any());
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarLog(1)).thenThrow(new IllegalStateException("falha interna de auditoria"));

        mvc.perform(get(BASE + "/logs/1").with(auditor()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.ERRO_GENERICO.getErrorMessage()))
                .andExpect(content().string(not(containsString("falha interna de auditoria"))));
    }

    @Test
    void listarLogsEncaminhaFiltrosEPaginacao() throws Exception {
        when(service.listarLogs(any(LogSistemaFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(LogSistemaResponse.builder()
                        .id(1).acao(AcaoLog.LOGIN).nomeUsuario("admin").build())));

        mvc.perform(get(BASE + "/logs")
                        .with(auditor())
                        .param("usuarioId", "4")
                        .param("acao", "UPDATE")
                        .param("tabela", "mesa")
                        .param("registroId", "10")
                        .param("dataInicial", "2026-03-01T00:00:00")
                        .param("dataFinal", "2026-04-01T00:00:00")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "tabela,asc"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].acao").value("LOGIN"))
                .andExpect(jsonPath("$.content[0].token").doesNotExist());

        var filtro = org.mockito.ArgumentCaptor.forClass(LogSistemaFilter.class);
        var pagina = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(service).listarLogs(filtro.capture(), pagina.capture());
        assertEqualsFiltro(filtro.getValue());
        org.junit.jupiter.api.Assertions.assertEquals(2, pagina.getValue().getPageNumber());
        org.junit.jupiter.api.Assertions.assertEquals(5, pagina.getValue().getPageSize());
        org.junit.jupiter.api.Assertions.assertEquals(
                org.springframework.data.domain.Sort.Direction.ASC,
                pagina.getValue().getSort().getOrderFor("tabela").getDirection());
    }

    @Test
    void listarLoginsEncaminhaPeriodoENaoExpoeSenha() throws Exception {
        when(service.listarLogins(any(LoginHistoricoFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(LoginHistoricoResponse.builder()
                        .id(2).usuarioId(4).login("admin").ip("203.0.113.10").navegador("Mozilla/5.0").build())));

        mvc.perform(get(BASE + "/logins")
                        .with(auditor())
                        .param("usuarioId", "4")
                        .param("dataInicial", "2026-03-01T00:00:00")
                        .param("dataFinal", "2026-04-01T00:00:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].login").value("admin"))
                .andExpect(jsonPath("$.content[0].senha").doesNotExist())
                .andExpect(jsonPath("$.content[0].token").doesNotExist());

        var filtro = org.mockito.ArgumentCaptor.forClass(LoginHistoricoFilter.class);
        verify(service).listarLogins(filtro.capture(), any(Pageable.class));
        org.junit.jupiter.api.Assertions.assertEquals(4, filtro.getValue().getUsuarioId());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDateTime.of(2026, 3, 1, 0, 0), filtro.getValue().getDataInicial());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDateTime.of(2026, 4, 1, 0, 0), filtro.getValue().getDataFinal());
    }

    @Test
    void listarSessoesEncaminhaEstadoENaoDevolveHash() throws Exception {
        when(service.listarSessoes(any(SessaoUsuarioFilter.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(SessaoUsuarioResponse.builder()
                        .id(3).usuarioId(4).login("admin").ativa(false).ip("203.0.113.10").build())));

        mvc.perform(get(BASE + "/sessoes")
                        .with(auditor())
                        .param("usuarioId", "4")
                        .param("ativa", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].ativa").value(false))
                .andExpect(jsonPath("$.content[0].login").value("admin"))
                .andExpect(jsonPath("$.content[0].token").doesNotExist());

        var filtro = org.mockito.ArgumentCaptor.forClass(SessaoUsuarioFilter.class);
        verify(service).listarSessoes(filtro.capture(), any(Pageable.class));
        org.junit.jupiter.api.Assertions.assertEquals(4, filtro.getValue().getUsuarioId());
        org.junit.jupiter.api.Assertions.assertEquals(Boolean.FALSE, filtro.getValue().getAtiva());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor auditor() {
        return user("auditor").authorities(new SimpleGrantedAuthority("AUDITORIA_VISUALIZAR"));
    }

    private static void assertEqualsFiltro(LogSistemaFilter filtro) {
        org.junit.jupiter.api.Assertions.assertEquals(4, filtro.getUsuarioId());
        org.junit.jupiter.api.Assertions.assertEquals(AcaoLog.UPDATE, filtro.getAcao());
        org.junit.jupiter.api.Assertions.assertEquals("mesa", filtro.getTabela());
        org.junit.jupiter.api.Assertions.assertEquals(10, filtro.getRegistroId());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDateTime.of(2026, 3, 1, 0, 0), filtro.getDataInicial());
        org.junit.jupiter.api.Assertions.assertEquals(LocalDateTime.of(2026, 4, 1, 0, 0), filtro.getDataFinal());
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

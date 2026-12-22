package com.corleone.dashboard.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.dashboard.dto.AgrupamentoPeriodo;
import com.corleone.dashboard.dto.DashboardAdministrativoResponse;
import com.corleone.dashboard.dto.DashboardOperacionalResponse;
import com.corleone.dashboard.service.DashboardService;
import com.corleone.exception.BusinessException;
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
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = DashboardController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, DashboardControllerWebMvcTest.FiltroQueNaoLerToken.class})
class DashboardControllerWebMvcTest {

    @Autowired MockMvc mvc;
    @MockitoBean DashboardService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaOsDoisDashboards() throws Exception {
        mvc.perform(get("/v1/api/dashboard/administrativo"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get("/v1/api/dashboard/operacional"))
                .andExpect(status().isUnauthorized());

        verify(service, never()).administrativo(any());
        verify(service, never()).operacional();
    }

    @Test
    void semPermissaoDashboardNegaAcesso() throws Exception {
        mvc.perform(get("/v1/api/dashboard/operacional")
                        .with(user("consulta").authorities(new SimpleGrantedAuthority("CLIENTE_VISUALIZAR"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));

        verify(service, never()).operacional();
    }

    @Test
    void dashboardAutorizadoDevolveIndicadores() throws Exception {
        when(service.operacional()).thenReturn(DashboardOperacionalResponse.builder()
                .pedidosEmAndamento(8L).mesasLivres(3L).caixasAbertos(1L).build());
        when(service.administrativo(any())).thenReturn(DashboardAdministrativoResponse.builder()
                .agrupamento(AgrupamentoPeriodo.DIARIO)
                .dataInicial(LocalDateTime.of(2026, 12, 1, 0, 0))
                .dataFinal(LocalDateTime.of(2026, 12, 23, 0, 0)).build());

        mvc.perform(get("/v1/api/dashboard/operacional")
                        .with(user("gestor").authorities(new SimpleGrantedAuthority("DASHBOARD_VISUALIZAR"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pedidosEmAndamento").value(8))
                .andExpect(jsonPath("$.mesasLivres").value(3));
        mvc.perform(get("/v1/api/dashboard/administrativo")
                        .with(user("gestor").authorities(new SimpleGrantedAuthority("DASHBOARD_VISUALIZAR")))
                        .param("dataInicial", "2026-12-01T00:00:00")
                        .param("dataFinal", "2026-12-23T00:00:00")
                        .param("agrupamento", "SEMANAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agrupamento").value("DIARIO"));

        verify(service).administrativo(any());
        verify(service).operacional();
    }

    @Test
    void periodoInvalidoRespondeErroDeRegra() throws Exception {
        when(service.administrativo(any()))
                .thenThrow(new BusinessException(ErrorEnum.DASHBOARD_PERIODO_INVALIDO));

        mvc.perform(get("/v1/api/dashboard/administrativo")
                        .with(user("gestor").authorities(new SimpleGrantedAuthority("DASHBOARD_VISUALIZAR")))
                        .param("dataInicial", "2026-12-23T00:00:00")
                        .param("dataFinal", "2026-12-01T00:00:00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.DASHBOARD_PERIODO_INVALIDO.getErrorCode()));
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.operacional()).thenThrow(new IllegalStateException("falha interna do dashboard"));

        mvc.perform(get("/v1/api/dashboard/operacional")
                        .with(user("gestor").authorities(new SimpleGrantedAuthority("DASHBOARD_VISUALIZAR"))))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna do dashboard"))));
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

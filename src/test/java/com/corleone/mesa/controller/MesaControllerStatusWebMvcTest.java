package com.corleone.mesa.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.service.MesaService;
import com.corleone.security.JwtFilter;
import com.corleone.shared.enums.StatusMesa;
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
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = MesaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, MesaControllerStatusWebMvcTest.FiltroQueNaoLerToken.class})
class MesaControllerStatusWebMvcTest {

    private static final String BASE = "/v1/api/mesas";

    @Autowired MockMvc mvc;
    @MockitoBean MesaService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void abrirFecharReservarECancelarEncaminhamId() throws Exception {
        when(service.abrirMesa(10)).thenReturn(MesaResponse.builder().id(10).status(StatusMesa.OCUPADA).build());
        when(service.fecharMesa(10)).thenReturn(MesaResponse.builder().id(10).status(StatusMesa.LIVRE).build());
        when(service.reservarMesa(10)).thenReturn(MesaResponse.builder().id(10).status(StatusMesa.RESERVADA).build());
        when(service.cancelarReserva(10)).thenReturn(MesaResponse.builder().id(10).status(StatusMesa.LIVRE).build());

        mvc.perform(patch(BASE + "/10/abrir").with(autoridade("MESA_ABRIR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("OCUPADA"));
        mvc.perform(patch(BASE + "/10/fechar").with(autoridade("MESA_FECHAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("LIVRE"));
        mvc.perform(patch(BASE + "/10/reservar").with(autoridade("MESA_RESERVAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESERVADA"));
        mvc.perform(patch(BASE + "/10/cancelar-reserva").with(autoridade("MESA_CANCELAR_RESERVA")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("LIVRE"));

        verify(service).abrirMesa(10);
        verify(service).fecharMesa(10);
        verify(service).reservarMesa(10);
        verify(service).cancelarReserva(10);
    }

    @Test
    void transicaoInvalidaRespondeErroDeNegocio() throws Exception {
        when(service.abrirMesa(10)).thenThrow(new BusinessException(ErrorEnum.MESA_NAO_DISPONIVEL));
        doThrow(new BusinessException(ErrorEnum.MESA_EM_USO)).when(service).desativar(10);

        mvc.perform(patch(BASE + "/10/abrir").with(autoridade("MESA_ABRIR")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.MESA_NAO_DISPONIVEL.getErrorCode()));
    }

    @Test
    void falhaInternaNaoExibeDetalhe() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de mesa"));

        mvc.perform(get(BASE + "/1").with(autoridade("MESA_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de mesa"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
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

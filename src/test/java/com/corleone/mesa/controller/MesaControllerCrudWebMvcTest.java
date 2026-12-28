package com.corleone.mesa.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = MesaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, MesaControllerCrudWebMvcTest.FiltroQueNaoLerToken.class})
class MesaControllerCrudWebMvcTest {

    private static final String BASE = "/v1/api/mesas";

    @Autowired MockMvc mvc;
    @MockitoBean MesaService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void criarDevolveMesaLivre() throws Exception {
        when(service.criar(any())).thenReturn(MesaResponse.builder()
                .id(10).numero(4).capacidade(6).status(StatusMesa.LIVRE).ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("MESA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.numero").value(4))
                .andExpect(jsonPath("$.status").value("LIVRE"));
    }

    @Test
    void cadastroRejeitaNumeroInvalidoSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("MESA_CRIAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"numero":0,"capacidade":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='numero')]").exists());
        verify(service, never()).criar(any());
    }

    @Test
    void buscarListarAtualizarEDesativarEncaminhamId() throws Exception {
        when(service.buscarPorId(10)).thenReturn(MesaResponse.builder().id(10).numero(4).build());
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                MesaResumoResponse.builder().id(10).numero(4).status(StatusMesa.LIVRE).build())));
        when(service.atualizar(eq(10), any())).thenReturn(MesaResponse.builder().id(10).numero(5).build());

        mvc.perform(get(BASE + "/10").with(autoridade("MESA_VISUALIZAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(10));
        mvc.perform(get(BASE).with(autoridade("MESA_VISUALIZAR")).param("numero", "4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].numero").value(4));
        mvc.perform(put(BASE + "/10").with(autoridade("MESA_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"numero":5,"capacidade":8}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.numero").value(5));
        mvc.perform(delete(BASE + "/10").with(autoridade("MESA_EXCLUIR")))
                .andExpect(status().isNoContent());

        var pedido = org.mockito.ArgumentCaptor.forClass(MesaRequest.class);
        verify(service).atualizar(eq(10), pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals(5, pedido.getValue().getNumero());
        verify(service).desativar(10);
    }

    @Test
    void mesaInexistenteENumeroDuplicadoSaoConvertidos() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.MESA_NAO_ENCONTRADA));
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.MESA_JA_CADASTRADA));

        mvc.perform(get(BASE + "/9").with(autoridade("MESA_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.MESA_NAO_ENCONTRADA.getErrorCode()));
        mvc.perform(post(BASE).with(autoridade("MESA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.MESA_JA_CADASTRADA.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("MESA_VISUALIZAR")))
                .andExpect(status().isBadRequest());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"numero":4,"capacidade":6}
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

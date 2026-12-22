package com.corleone.endereco.controller;

import com.corleone.endereco.dto.EnderecoResponse;
import com.corleone.endereco.dto.EnderecoResumoResponse;
import com.corleone.endereco.service.EnderecoService;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.config.SecurityConfig;
import com.corleone.security.JwtFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

@WebMvcTest(
        controllers = EnderecoController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@AutoConfigureMockMvc(addFilters = false)
@Import({SecurityConfig.class, EnderecoControllerWebMvcTest.NoopJwtFilterConfig.class})
class EnderecoControllerWebMvcTest {

    private static final String BASE = "/v1/api/enderecos";

    @Autowired MockMvc mvc;
    @MockitoBean EnderecoService service;

    @TestConfiguration
    @EnableMethodSecurity(proxyTargetClass = true)
    static class NoopJwtFilterConfig {
        @Bean
        JwtFilter jwtFilter() {
            return new JwtFilter(null, null, null) {
                @Override
                protected void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain
                ) throws ServletException, java.io.IOException {
                    filterChain.doFilter(request, response);
                }
            };
        }
    }

    @Test
    void criarValidoRetorna201() throws Exception {
        when(service.criar(any())).thenReturn(EnderecoResponse.builder()
                .id(4).logradouro("Rua A").numero(10).cidade("Campinas").estado("SP").build());

        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.cidade").value("Campinas"));
    }

    @Test
    void validacaoRejeitaCamposObrigatoriosNumeroEEstadoInvalido() throws Exception {
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("""
                {"logradouro":"","numero":0,"bairro":"","cidade":"","estado":"ZZ"}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='logradouro')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='numero')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='bairro')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='cidade')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='estado')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void buscarListarAtualizarEExcluirRetornamStatusEsperados() throws Exception {
        when(service.buscarPorId(4)).thenReturn(EnderecoResponse.builder().id(4).cidade("Campinas").build());
        when(service.listar()).thenReturn(List.of(EnderecoResumoResponse.builder().id(4).cidade("Campinas").build()));
        when(service.atualizar(any(), any())).thenReturn(EnderecoResponse.builder().id(4).estado("SP").build());

        mvc.perform(get(BASE + "/4")).andExpect(status().isOk())
                .andExpect(jsonPath("$.cidade").value("Campinas"));
        mvc.perform(get(BASE)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(4));
        mvc.perform(put(BASE + "/4").contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("SP"));
        mvc.perform(delete(BASE + "/4")).andExpect(status().isNoContent());

        verify(service).atualizar(org.mockito.ArgumentMatchers.eq(4), any());
        verify(service).excluir(4);
    }

    @Test
    void errosDeDominioEIdInvalidoSaoConvertidos() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.ENDERECO_NAO_ENCONTRADO));
        doThrow(new BusinessException(ErrorEnum.ENDERECO_EM_USO)).when(service).excluir(5);

        mvc.perform(get(BASE + "/4")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ENDERECO_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(get(BASE + "/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
        mvc.perform(delete(BASE + "/5")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ENDERECO_EM_USO.getErrorCode()));
    }

    private static String jsonValido() {
        return """
                {"logradouro":"Rua A","numero":10,"complemento":"Apto 2","bairro":"Centro","cidade":"Campinas","estado":"SP"}
                """;
    }
}

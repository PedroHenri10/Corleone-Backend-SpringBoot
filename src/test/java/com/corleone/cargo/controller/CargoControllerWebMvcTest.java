package com.corleone.cargo.controller;

import com.corleone.cargo.dto.CargoRequest;
import com.corleone.cargo.dto.CargoResponse;
import com.corleone.cargo.service.CargoService;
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
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CargoController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, CargoControllerWebMvcTest.FiltroQueNaoLerToken.class})
class CargoControllerWebMvcTest {

    private static final String BASE = "/v1/api/cargos";

    @Autowired MockMvc mvc;
    @MockitoBean CargoService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/4")).andExpect(status().isUnauthorized());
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
        mvc.perform(post(BASE).with(autoridade("CARGO_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/4").with(autoridade("CARGO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/4").with(autoridade("CARGO_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("CARGO_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar();
    }

    @Test
    void criarDevolveCargoCriadoComLocation() throws Exception {
        when(service.criar(any())).thenReturn(CargoResponse.builder()
                .id(4).nome("Gerente").salarioBase(new BigDecimal("3500.00")).ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("CARGO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/cargos/4"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Gerente"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void validacaoRejeitaNomeSalarioEDescricaoInvalidosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CARGO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \",\"salarioBase\":-1,\"descricao\":\"" + "a".repeat(256) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='salarioBase')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='descricao')]").exists());

        mvc.perform(post(BASE).with(autoridade("CARGO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void nomeDuplicadoRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.CARGO_JA_CADASTRADO));

        mvc.perform(post(BASE).with(autoridade("CARGO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CARGO_JA_CADASTRADO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.CARGO_JA_CADASTRADO.getErrorMessage()));
    }

    @Test
    void buscarInexistenteEIdInvalido() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.CARGO_NAO_ENCONTRADO));

        mvc.perform(get(BASE + "/4").with(autoridade("CARGO_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CARGO_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("CARGO_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void listarAtualizarEDesativarUsamOsDadosDaRota() throws Exception {
        when(service.listar()).thenReturn(List.of(CargoResponse.builder().id(4).nome("Gerente").ativo(true).build()));
        when(service.atualizar(eq(4), any())).thenReturn(CargoResponse.builder()
                .id(4).nome("Coordenador").ativo(true).build());

        mvc.perform(get(BASE).with(autoridade("CARGO_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Gerente"));
        mvc.perform(put(BASE + "/4").with(autoridade("CARGO_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Coordenador\",\"salarioBase\":3000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Coordenador"));
        mvc.perform(delete(BASE + "/4").with(autoridade("CARGO_EXCLUIR")))
                .andExpect(status().isNoContent());

        verify(service).atualizar(eq(4), any(CargoRequest.class));
        verify(service).desativar(4);
    }

    @Test
    void cargoInativoResponde422() throws Exception {
        doThrow(new BusinessException(ErrorEnum.CARGO_INATIVO)).when(service).desativar(4);

        mvc.perform(delete(BASE + "/4").with(autoridade("CARGO_EXCLUIR")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CARGO_INATIVO.getErrorCode()));
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de cargo"));

        mvc.perform(get(BASE + "/1").with(autoridade("CARGO_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de cargo"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Gerente","descricao":"Gestão da pizzaria","salarioBase":3500.00}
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

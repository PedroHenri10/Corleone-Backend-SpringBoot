package com.corleone.categoria.controller;

import com.corleone.categoria.dto.CategoriaRequest;
import com.corleone.categoria.dto.CategoriaResponse;
import com.corleone.categoria.dto.CategoriaResumoResponse;
import com.corleone.categoria.service.CategoriaService;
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
        controllers = CategoriaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, CategoriaControllerWebMvcTest.FiltroQueNaoLerToken.class})
class CategoriaControllerWebMvcTest {

    private static final String BASE = "/v1/api/categorias";

    @Autowired MockMvc mvc;
    @MockitoBean CategoriaService service;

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
        mvc.perform(post(BASE).with(autoridade("CATEGORIA_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/4").with(autoridade("CATEGORIA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/4").with(autoridade("CATEGORIA_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("CATEGORIA_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar();
    }

    @Test
    void criarDevolveCategoriaCriadaComLocation() throws Exception {
        when(service.criar(any())).thenReturn(CategoriaResponse.builder()
                .id(4).nome("Pizzas").descricao("Salgadas").ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("CATEGORIA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/categorias/4"))
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Pizzas"));
    }

    @Test
    void validacaoRejeitaNomeEDescricaoInvalidosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CATEGORIA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \",\"descricao\":\"" + "a".repeat(256) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='descricao')]").exists());

        mvc.perform(post(BASE).with(autoridade("CATEGORIA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void nomeDuplicadoRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.CATEGORIA_JA_CADASTRADA));

        mvc.perform(post(BASE).with(autoridade("CATEGORIA_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CATEGORIA_JA_CADASTRADA.getErrorCode()));
    }

    @Test
    void buscarInexistenteEIdInvalido() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.CATEGORIA_NAO_ENCONTRADA));

        mvc.perform(get(BASE + "/4").with(autoridade("CATEGORIA_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CATEGORIA_NAO_ENCONTRADA.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("CATEGORIA_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void listarAtualizarEDesativarUsamOsDadosDaRota() throws Exception {
        when(service.listar()).thenReturn(List.of(CategoriaResumoResponse.builder()
                .id(4).nome("Pizzas").ativo(true).build()));
        when(service.atualizar(eq(4), any())).thenReturn(CategoriaResponse.builder()
                .id(4).nome("Doces").ativo(true).build());

        mvc.perform(get(BASE).with(autoridade("CATEGORIA_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Pizzas"));
        mvc.perform(put(BASE + "/4").with(autoridade("CATEGORIA_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Doces\",\"descricao\":\"Doces\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Doces"));
        mvc.perform(delete(BASE + "/4").with(autoridade("CATEGORIA_EXCLUIR")))
                .andExpect(status().isNoContent());

        verify(service).atualizar(eq(4), any(CategoriaRequest.class));
        verify(service).desativar(4);
    }

    @Test
    void categoriaInativaResponde422() throws Exception {
        doThrow(new BusinessException(ErrorEnum.CATEGORIA_INATIVO)).when(service).desativar(4);

        mvc.perform(delete(BASE + "/4").with(autoridade("CATEGORIA_EXCLUIR")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CATEGORIA_INATIVO.getErrorCode()));
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de categoria"));

        mvc.perform(get(BASE + "/1").with(autoridade("CATEGORIA_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de categoria"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Pizzas","descricao":"Pizzas salgadas"}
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

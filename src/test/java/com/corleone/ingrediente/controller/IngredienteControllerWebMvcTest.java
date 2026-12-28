package com.corleone.ingrediente.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.ingrediente.dto.IngredienteRequest;
import com.corleone.ingrediente.dto.IngredienteResponse;
import com.corleone.ingrediente.dto.IngredienteResumoResponse;
import com.corleone.ingrediente.service.IngredienteService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = IngredienteController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, IngredienteControllerWebMvcTest.FiltroQueNaoLerToken.class})
class IngredienteControllerWebMvcTest {

    private static final String BASE = "/v1/api/ingredientes";

    @Autowired MockMvc mvc;
    @MockitoBean IngredienteService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsRotas() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.NAO_AUTENTICADO.getErrorCode()));
        mvc.perform(get(BASE + "/3")).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(put(BASE + "/3").contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(BASE + "/3")).andExpect(status().isUnauthorized());

        verify(service, never()).listar(any(), any());
        verify(service, never()).criar(any());
    }

    @Test
    void cadaOperacaoExigeAPermissaoCorrespondente() throws Exception {
        mvc.perform(post(BASE).with(autoridade("INGREDIENTE_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/3").with(autoridade("INGREDIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/3").with(autoridade("INGREDIENTE_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("INGREDIENTE_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void criarDevolveIngredienteAtivo() throws Exception {
        when(service.criar(any())).thenReturn(IngredienteResponse.builder()
                .id(3).nome("Mussarela").unidade("KG")
                .custoUnitario(new BigDecimal("28.50")).ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("INGREDIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.nome").value("Mussarela"))
                .andExpect(jsonPath("$.unidade").value("KG"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void cadastroRejeitaCamposInvalidosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("INGREDIENTE_CRIAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" ","unidade":" ","custoUnitario":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='unidade')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='custoUnitario')]").exists());

        mvc.perform(post(BASE).with(autoridade("INGREDIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='unidade')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='custoUnitario')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void nomeDuplicadoRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.INGREDIENTE_JA_CADASTRADO));

        mvc.perform(post(BASE).with(autoridade("INGREDIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.INGREDIENTE_JA_CADASTRADO.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.INGREDIENTE_JA_CADASTRADO.getErrorMessage()));
    }

    @Test
    void buscarListarEDesativarEncaminhamIdEFiltros() throws Exception {
        when(service.buscarPorId(3)).thenReturn(IngredienteResponse.builder().id(3).nome("Mussarela").build());
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                IngredienteResumoResponse.builder().id(3).nome("Mussarela").unidade("KG").ativo(true).build())));

        mvc.perform(get(BASE + "/3").with(autoridade("INGREDIENTE_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3));
        mvc.perform(get(BASE).with(autoridade("INGREDIENTE_VISUALIZAR"))
                        .param("nome", "Mussarela")
                        .param("unidade", "KG")
                        .param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Mussarela"));
        mvc.perform(delete(BASE + "/3").with(autoridade("INGREDIENTE_EXCLUIR")))
                .andExpect(status().isNoContent());

        verify(service).buscarPorId(3);
        verify(service).listar(any(), any());
        verify(service).desativar(3);
    }

    @Test
    void atualizarUsaOIdDaRota() throws Exception {
        when(service.atualizar(eq(3), any())).thenReturn(IngredienteResponse.builder()
                .id(3).nome("Calabresa").unidade("UN").ativo(true).build());

        mvc.perform(put(BASE + "/3").with(autoridade("INGREDIENTE_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Calabresa","unidade":"UN","custoUnitario":12.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Calabresa"));

        var pedido = org.mockito.ArgumentCaptor.forClass(IngredienteRequest.class);
        verify(service).atualizar(eq(3), pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals("Calabresa", pedido.getValue().getNome());
        org.junit.jupiter.api.Assertions.assertEquals("UN", pedido.getValue().getUnidade());
    }

    @Test
    void errosDeDominioEIdentificadorInvalidoSaoConvertidos() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.INGREDIENTE_NAO_ENCONTRADO));
        doThrow(new BusinessException(ErrorEnum.INGREDIENTE_INATIVO)).when(service).desativar(9);

        mvc.perform(get(BASE + "/9").with(autoridade("INGREDIENTE_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.INGREDIENTE_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(delete(BASE + "/9").with(autoridade("INGREDIENTE_EXCLUIR")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.INGREDIENTE_INATIVO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("INGREDIENTE_VISUALIZAR")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de ingrediente"));

        mvc.perform(get(BASE + "/1").with(autoridade("INGREDIENTE_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de ingrediente"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Mussarela","descricao":"Queijo fatiado","unidade":"KG","custoUnitario":28.50,"estoqueMinimo":5.000}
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

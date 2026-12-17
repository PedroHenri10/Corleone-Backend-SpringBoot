package com.corleone.borda.controller;

import com.corleone.borda.dto.BordaRequest;
import com.corleone.borda.dto.BordaResponse;
import com.corleone.borda.dto.BordaResumoResponse;
import com.corleone.borda.service.BordaService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = BordaController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, BordaControllerWebMvcTest.FiltroQueNaoLerToken.class})
class BordaControllerWebMvcTest {

    private static final String BASE = "/v1/api/bordas";

    @Autowired MockMvc mvc;
    @MockitoBean BordaService service;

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
        mvc.perform(post(BASE).with(autoridade("BORDA_VISUALIZAR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/4").with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/4").with(autoridade("BORDA_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("BORDA_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar();
    }

    @Test
    void criarDevolveBordaAtiva() throws Exception {
        when(service.criar(any())).thenReturn(BordaResponse.builder()
                .id(4).nome("Catupiry").preco(new BigDecimal("8.50")).ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Catupiry"))
                .andExpect(jsonPath("$.preco").value(8.50))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void cadastroRejeitaNomeEPrecoInvalidosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":" ","preco":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='preco')]").exists());

        mvc.perform(post(BASE).with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='preco')]").exists());

        String nomeLongo = "a".repeat(81);
        mvc.perform(post(BASE).with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nomeLongo + "\",\"preco\":0.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void nomeDuplicadoRespondeConflito() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.BORDA_JA_CADASTRADA));

        mvc.perform(post(BASE).with(autoridade("BORDA_CRIAR")).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.BORDA_JA_CADASTRADA.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.BORDA_JA_CADASTRADA.getErrorMessage()));
    }

    @Test
    void buscarInexistenteEIdentificadorInvalido() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.BORDA_NAO_ENCONTRADA));

        mvc.perform(get(BASE + "/4").with(autoridade("BORDA_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.BORDA_NAO_ENCONTRADA.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.BORDA_NAO_ENCONTRADA.getErrorMessage()));

        mvc.perform(get(BASE + "/abc").with(autoridade("BORDA_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void listarDevolveOResumoDasAtivas() throws Exception {
        when(service.listar()).thenReturn(List.of(BordaResumoResponse.builder()
                .id(4).nome("Catupiry").preco(new BigDecimal("8.50")).ativo(true).build()));

        mvc.perform(get(BASE).with(autoridade("BORDA_VISUALIZAR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Catupiry"))
                .andExpect(jsonPath("$[0].ativo").value(true));
    }

    @Test
    void atualizarEDesativarUsamOIdDaRota() throws Exception {
        when(service.atualizar(eq(4), any())).thenReturn(BordaResponse.builder()
                .id(4).nome("Cheddar").preco(new BigDecimal("6.00")).ativo(true).build());

        mvc.perform(put(BASE + "/4").with(autoridade("BORDA_EDITAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cheddar","preco":6.00}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cheddar"));

        mvc.perform(delete(BASE + "/4").with(autoridade("BORDA_EXCLUIR")))
                .andExpect(status().isNoContent());

        var pedido = org.mockito.ArgumentCaptor.forClass(BordaRequest.class);
        verify(service).atualizar(eq(4), pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals("Cheddar", pedido.getValue().getNome());
        org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("6.00"), pedido.getValue().getPreco());
        verify(service).desativar(4);
    }

    @Test
    void bordaJaInativaRespondeDadosInvalidos() throws Exception {
        doThrow(new BusinessException(ErrorEnum.BORDA_INATIVA)).when(service).desativar(4);

        mvc.perform(delete(BASE + "/4").with(autoridade("BORDA_EXCLUIR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.BORDA_INATIVA.getErrorCode()))
                .andExpect(jsonPath("$.mensagem").value(ErrorEnum.BORDA_INATIVA.getErrorMessage()));
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de borda"));

        mvc.perform(get(BASE + "/1").with(autoridade("BORDA_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de borda"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Catupiry","preco":8.50}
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

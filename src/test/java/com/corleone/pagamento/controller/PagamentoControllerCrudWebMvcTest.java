package com.corleone.pagamento.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.dto.PagamentoRequest;
import com.corleone.pagamento.dto.PagamentoResponse;
import com.corleone.pagamento.dto.PagamentoResumoResponse;
import com.corleone.pagamento.service.PagamentoService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = PagamentoController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, PagamentoControllerCrudWebMvcTest.FiltroQueNaoLerToken.class})
class PagamentoControllerCrudWebMvcTest {

    private static final String BASE = "/v1/api/pagamentos";

    @Autowired MockMvc mvc;
    @MockitoBean PagamentoService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void criarDevolvePagamentoAtivo() throws Exception {
        when(service.criar(any())).thenReturn(PagamentoResponse.builder()
                .id(1).nome("Pix").requerTroco(false).ativo(true).build());

        mvc.perform(post(BASE).with(autoridade("PAGAMENTO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Pix"))
                .andExpect(jsonPath("$.ativo").value(true));
    }

    @Test
    void cadastroRejeitaCamposInvalidosSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("PAGAMENTO_CRIAR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='requerTroco')]").exists());
        verify(service, never()).criar(any());
    }

    @Test
    void buscarListarAtualizarAtivarEDesativarEncaminhamId() throws Exception {
        when(service.buscarPorId(1)).thenReturn(PagamentoResponse.builder().id(1).nome("Pix").build());
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                PagamentoResumoResponse.builder().id(1).nome("Pix").ativo(true).build())));
        when(service.atualizar(eq(1), any())).thenReturn(PagamentoResponse.builder().id(1).nome("Cartão").build());
        when(service.ativar(1)).thenReturn(PagamentoResponse.builder().id(1).ativo(true).build());
        when(service.desativar(1)).thenReturn(PagamentoResponse.builder().id(1).ativo(false).build());

        mvc.perform(get(BASE + "/1").with(autoridade("PAGAMENTO_VISUALIZAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(1));
        mvc.perform(get(BASE).with(autoridade("PAGAMENTO_VISUALIZAR")).param("nome", "Pix"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].nome").value("Pix"));
        mvc.perform(put(BASE + "/1").with(autoridade("PAGAMENTO_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Cartão","requerTroco":true}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Cartão"));
        mvc.perform(patch(BASE + "/1/ativar").with(autoridade("PAGAMENTO_EDITAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ativo").value(true));
        mvc.perform(patch(BASE + "/1/desativar").with(autoridade("PAGAMENTO_EDITAR")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ativo").value(false));

        var pedido = org.mockito.ArgumentCaptor.forClass(PagamentoRequest.class);
        verify(service).atualizar(eq(1), pedido.capture());
        org.junit.jupiter.api.Assertions.assertEquals("Cartão", pedido.getValue().getNome());
        verify(service).ativar(1);
        verify(service).desativar(1);
    }

    @Test
    void errosDeDominioSaoConvertidos() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO));
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.PAGAMENTO_JA_CADASTRADO));

        mvc.perform(get(BASE + "/9").with(autoridade("PAGAMENTO_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(post(BASE).with(autoridade("PAGAMENTO_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.PAGAMENTO_JA_CADASTRADO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("PAGAMENTO_VISUALIZAR")))
                .andExpect(status().isBadRequest());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Pix","requerTroco":false}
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

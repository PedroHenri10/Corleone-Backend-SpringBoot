package com.corleone.fornecedor.controller;

import com.corleone.config.SecurityConfig;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.dto.FornecedorResponse;
import com.corleone.fornecedor.dto.FornecedorResumoResponse;
import com.corleone.fornecedor.service.FornecedorService;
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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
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
        controllers = FornecedorController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, FornecedorControllerWebMvcTest.FiltroQueNaoLerToken.class})
class FornecedorControllerWebMvcTest {

    private static final String BASE = "/v1/api/fornecedores";

    @Autowired MockMvc mvc;
    @MockitoBean FornecedorService service;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void semAutenticacaoNegaTodasAsOperacoes() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isUnauthorized());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete(BASE + "/1")).andExpect(status().isUnauthorized());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void permissoesSaoSeparadasPorOperacao() throws Exception {
        mvc.perform(post(BASE).with(visualizar()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido())).andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(criar())).andExpect(status().isForbidden());
        mvc.perform(put(BASE + "/1").with(criar()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido())).andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/1").with(editar())).andExpect(status().isForbidden());
    }

    @Test
    void criarEAtualizarRetornamFornecedor() throws Exception {
        when(service.criar(any())).thenReturn(FornecedorResponse.builder()
                .id(4).nome("Distribuidora Alfa").cnpj("12345678000190").ativo(true).build());
        when(service.atualizar(eq(4), any())).thenReturn(FornecedorResponse.builder()
                .id(4).nome("Alfa Atualizada").ativo(true).build());

        mvc.perform(post(BASE).with(criar()).contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Distribuidora Alfa"));
        mvc.perform(put(BASE + "/4").with(editar()).contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Alfa Atualizada"));
    }

    @Test
    void validacaoRejeitaCamposObrigatorios() throws Exception {
        mvc.perform(post(BASE).with(criar()).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='cnpj')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='enderecoId')]").exists());
        verify(service, never()).criar(any());
    }

    @Test
    void buscarListarEDesativarEncaminhamIdEFiltros() throws Exception {
        when(service.buscarPorId(4)).thenReturn(FornecedorResponse.builder().id(4).nome("Alfa").build());
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                FornecedorResumoResponse.builder().id(4).nome("Alfa").ativo(true).build())));

        mvc.perform(get(BASE + "/4").with(visualizar()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(4));
        mvc.perform(get(BASE).with(visualizar()).param("nome", "Alfa").param("ativo", "true"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].nome").value("Alfa"));
        mvc.perform(delete(BASE + "/4").with(excluir())).andExpect(status().isNoContent());

        verify(service).buscarPorId(4);
        verify(service).listar(any(), any());
        verify(service).desativar(4);
    }

    @Test
    void errosDeDominioEIdentificadorInvalidoSaoConvertidos() throws Exception {
        when(service.buscarPorId(9)).thenThrow(new ResourceNotFoundException(ErrorEnum.FORNECEDOR_NAO_ENCONTRADO));
        doThrow(new BusinessException(ErrorEnum.FORNECEDOR_INATIVO)).when(service).desativar(9);

        mvc.perform(get(BASE + "/9").with(visualizar()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.FORNECEDOR_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(delete(BASE + "/9").with(excluir()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.FORNECEDOR_INATIVO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(visualizar()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void falhaInternaNaoExibeMensagemInterna() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("detalhe confidencial"));

        mvc.perform(get(BASE + "/1").with(visualizar()))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(not(containsString("detalhe confidencial"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor visualizar() {
        return user("consulta").authorities(new SimpleGrantedAuthority("FORNECEDOR_VISUALIZAR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor criar() {
        return user("criador").authorities(new SimpleGrantedAuthority("FORNECEDOR_CRIAR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor editar() {
        return user("editor").authorities(new SimpleGrantedAuthority("FORNECEDOR_EDITAR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor excluir() {
        return user("exclusao").authorities(new SimpleGrantedAuthority("FORNECEDOR_EXCLUIR"));
    }

    private static String jsonValido() {
        return """
                {"nome":"Distribuidora Alfa","nomeFantasia":"Alfa","cnpj":"12.345.678/0001-90",
                 "telefone":"(19)99999-9999","email":"contato@alfa.com","enderecoId":2}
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

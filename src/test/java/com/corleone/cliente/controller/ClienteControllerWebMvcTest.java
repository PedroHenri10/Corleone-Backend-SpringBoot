package com.corleone.cliente.controller;

import com.corleone.cliente.dto.ClienteFiltro;
import com.corleone.cliente.dto.ClienteRequest;
import com.corleone.cliente.dto.ClienteResponse;
import com.corleone.cliente.dto.ClienteResumoResponse;
import com.corleone.cliente.service.ClienteService;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
        controllers = ClienteController.class,
        properties = "app.cors.allowed-origins=http://localhost",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class)
)
@Import({SecurityConfig.class, ClienteControllerWebMvcTest.FiltroQueNaoLerToken.class})
class ClienteControllerWebMvcTest {

    private static final String BASE = "/v1/api/clientes";

    @Autowired MockMvc mvc;
    @MockitoBean ClienteService service;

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

        verify(service, never()).listar(any(), any());
        verify(service, never()).criar(any());
    }

    @Test
    void cadaOperacaoExigeAPermissaoCorrespondente() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CLIENTE_VISUALIZAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
        mvc.perform(put(BASE + "/4").with(autoridade("CLIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isForbidden());
        mvc.perform(delete(BASE + "/4").with(autoridade("CLIENTE_EDITAR")))
                .andExpect(status().isForbidden());
        mvc.perform(get(BASE).with(autoridade("CLIENTE_EXCLUIR")))
                .andExpect(status().isForbidden());

        verify(service, never()).criar(any());
        verify(service, never()).atualizar(any(), any());
        verify(service, never()).desativar(any());
        verify(service, never()).listar(any(), any());
    }

    @Test
    void criarDevolveClienteCriado() throws Exception {
        when(service.criar(any())).thenReturn(ClienteResponse.builder()
                .id(4).nome("Ana").email("ana@email.com").ativo(true).enderecoId(8).build());

        mvc.perform(post(BASE).with(autoridade("CLIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.email").value("ana@email.com"));
    }

    @Test
    void validacaoRejeitaCamposObrigatoriosEmailETamanhoSemChamarServico() throws Exception {
        mvc.perform(post(BASE).with(autoridade("CLIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \",\"telefone1\":\"\",\"email\":\"invalido\",\"enderecoId\":null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()))
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='telefone1')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='email')]").exists())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='enderecoId')]").exists());

        mvc.perform(post(BASE).with(autoridade("CLIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + "a".repeat(101) + "\",\"telefone1\":\"123\",\"email\":\"a@b.com\",\"enderecoId\":8}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[?(@.campo=='nome')]").exists());

        verify(service, never()).criar(any());
    }

    @Test
    void emailDuplicadoRespondeErroDeRegra() throws Exception {
        when(service.criar(any())).thenThrow(new BusinessException(ErrorEnum.EMAIL_JA_CADASTRADO));

        mvc.perform(post(BASE).with(autoridade("CLIENTE_CRIAR"))
                        .contentType(MediaType.APPLICATION_JSON).content(jsonValido()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.EMAIL_JA_CADASTRADO.getErrorCode()));
    }

    @Test
    void buscarInexistenteEIdInvalido() throws Exception {
        when(service.buscarPorId(4)).thenThrow(new ResourceNotFoundException(ErrorEnum.CLIENTE_NAO_ENCONTRADO));

        mvc.perform(get(BASE + "/4").with(autoridade("CLIENTE_VISUALIZAR")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CLIENTE_NAO_ENCONTRADO.getErrorCode()));
        mvc.perform(get(BASE + "/abc").with(autoridade("CLIENTE_VISUALIZAR")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void listarAtualizarEDesativarUsamOsDadosDaRota() throws Exception {
        when(service.listar(any(), any())).thenReturn(new PageImpl<>(List.of(
                ClienteResumoResponse.builder().id(4).nome("Ana").email("ana@email.com").build())));
        when(service.atualizar(eq(4), any())).thenReturn(ClienteResponse.builder()
                .id(4).nome("Ana Silva").email("ana@email.com").build());

        mvc.perform(get(BASE).with(autoridade("CLIENTE_VISUALIZAR"))
                        .param("nome", "Ana").param("email", "ANA@EMAIL.COM")
                        .param("ativo", "true").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Ana"));
        mvc.perform(put(BASE + "/4").with(autoridade("CLIENTE_EDITAR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonValido()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Silva"));
        mvc.perform(delete(BASE + "/4").with(autoridade("CLIENTE_EXCLUIR")))
                .andExpect(status().isNoContent());

        var filtro = org.mockito.ArgumentCaptor.forClass(ClienteFiltro.class);
        verify(service).listar(filtro.capture(), any(Pageable.class));
        org.junit.jupiter.api.Assertions.assertEquals("Ana", filtro.getValue().getNome());
        org.junit.jupiter.api.Assertions.assertEquals("ANA@EMAIL.COM", filtro.getValue().getEmail());
        org.junit.jupiter.api.Assertions.assertEquals(true, filtro.getValue().getAtivo());
        verify(service).atualizar(eq(4), any(ClienteRequest.class));
        verify(service).desativar(4);
    }

    @Test
    void clienteInativoResponde422() throws Exception {
        doThrow(new BusinessException(ErrorEnum.CLIENTE_INATIVO)).when(service).desativar(4);

        mvc.perform(delete(BASE + "/4").with(autoridade("CLIENTE_EXCLUIR")))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.CLIENTE_INATIVO.getErrorCode()));
    }

    @Test
    void falhaInesperadaNaoDevolveDetalheInterno() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new IllegalStateException("falha interna de cliente"));

        mvc.perform(get(BASE + "/1").with(autoridade("CLIENTE_VISUALIZAR")))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ERRO_GENERICO.getErrorCode()))
                .andExpect(content().string(not(containsString("falha interna de cliente"))));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor autoridade(String permissao) {
        return user("operador").authorities(new SimpleGrantedAuthority(permissao));
    }

    private static String jsonValido() {
        return """
                {"nome":"Ana","telefone1":"(19) 99999-9999","email":"ana@email.com","status":"ATIVO","enderecoId":8}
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

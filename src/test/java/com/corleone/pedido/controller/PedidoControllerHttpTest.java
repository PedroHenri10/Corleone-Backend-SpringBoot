package com.corleone.pedido.controller;

import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.BaseExceptionHandler;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.exceptionhandler.GenericExceptionHandler;
import com.corleone.exceptionhandler.ValidationExceptionHandler;
import com.corleone.pedido.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PedidoControllerHttpTest {

    private static final String PEDIDOS = "/v1/api/pedidos";
    private final PedidoService service = mock(PedidoService.class);
    private MockMvc mvc;

    @BeforeEach
    void prepararMvc() {
        mvc = MockMvcBuilders.standaloneSetup(new PedidoController(service))
                .setControllerAdvice(new GenericExceptionHandler(), new BaseExceptionHandler(),
                        new ValidationExceptionHandler())
                .build();
    }

    @Test
    void criacaoAceitaListaDeItensOmitida() throws Exception {
        mvc.perform(post(PEDIDOS).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"funcionarioId":1,"tipo":"BALCAO"}
                                """))
                .andExpect(status().isCreated());

        verify(service).criar(any());
    }

    @Test
    void criacaoRejeitaElementoNuloSemAtingirServico() throws Exception {
        mvc.perform(post(PEDIDOS).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"funcionarioId":1,"tipo":"BALCAO","itens":[null]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0].campo").value("itens[0]"));

        verifyNoInteractions(service);
    }

    @Test
    void parametroInvalidoRetornaErroDeRequisicao() throws Exception {
        mvc.perform(get(PEDIDOS + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.REQUEST_INVALIDO.getErrorCode()));
    }

    @Test
    void erroDeDominioNaoViraErroGenerico() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new ResourceNotFoundException(ErrorEnum.PEDIDO_NAO_ENCONTRADO));

        mvc.perform(get(PEDIDOS + "/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.PEDIDO_NAO_ENCONTRADO.getErrorCode()));
    }

    @Test
    void acessoNegadoNoControllerRetorna403() throws Exception {
        when(service.buscarPorId(1)).thenThrow(new AccessDeniedException("negado"));

        mvc.perform(get(PEDIDOS + "/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value(ErrorEnum.ACESSO_NEGADO.getErrorCode()));
    }
}

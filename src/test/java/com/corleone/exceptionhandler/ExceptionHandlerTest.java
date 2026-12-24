package com.corleone.exceptionhandler;

import com.corleone.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExceptionHandlerTest {

    @Test
    void trataExcecaoDeNegocioComStatusECodigoDoErro() {
        BaseExceptionHandler handler = new BaseExceptionHandler();

        var resposta = handler.handleBaseException(new BusinessException(ErrorEnum.CLIENTE_INATIVO));

        assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, resposta.getStatusCode());
        assertEquals(2023, resposta.getBody().getCodigo());
        assertEquals(ErrorEnum.CLIENTE_INATIVO.getErrorMessage(), resposta.getBody().getMensagem());
        assertNull(resposta.getBody().getDetalhes());
    }

    @Test
    void transformaErrosDeValidacaoEmDetalhesPorCampo() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("request", "produtoId", "O produto é obrigatório."),
                new FieldError("request", "quantidade", "A quantidade é obrigatória.")
        ));
        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException((MethodParameter) null, bindingResult);

        var resposta = new ValidationExceptionHandler().handleValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(1001, resposta.getBody().getCodigo());
        assertEquals(2, resposta.getBody().getDetalhes().size());
        assertEquals("produtoId", resposta.getBody().getDetalhes().getFirst().campo());
        assertEquals("A quantidade é obrigatória.", resposta.getBody().getDetalhes().get(1).mensagem());
    }

    @Test
    void trataAcessoNegadoComo403() {
        var resposta = new GenericExceptionHandler().handleAccessDenied();

        assertEquals(HttpStatus.FORBIDDEN, resposta.getStatusCode());
        assertEquals(ErrorEnum.ACESSO_NEGADO.getErrorCode(), resposta.getBody().getCodigo());
    }

    @Test
    void trataFalhaGenericaSemExporMensagemInterna() {
        var resposta = new GenericExceptionHandler()
                .handleException(new IllegalStateException("senha do banco"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resposta.getStatusCode());
        assertEquals(ErrorEnum.ERRO_GENERICO.getErrorCode(), resposta.getBody().getCodigo());
        assertEquals(ErrorEnum.ERRO_GENERICO.getErrorMessage(), resposta.getBody().getMensagem());
        assertNull(resposta.getBody().getDetalhes());
    }

    @Test
    void trataRequisicaoMalformadaComo400() {
        var resposta = new GenericExceptionHandler().handleRequestInvalido();

        assertEquals(HttpStatus.BAD_REQUEST, resposta.getStatusCode());
        assertEquals(ErrorEnum.REQUEST_INVALIDO.getErrorCode(), resposta.getBody().getCodigo());
    }
}

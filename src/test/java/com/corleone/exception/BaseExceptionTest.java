package com.corleone.exception;

import com.corleone.exceptionhandler.ErrorEnum;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class BaseExceptionTest {

    @Test
    void excecaoDeNegocioPreservaErroEMensagemPublica() {
        BusinessException exception = new BusinessException(ErrorEnum.CLIENTE_INATIVO);

        assertSame(ErrorEnum.CLIENTE_INATIVO, exception.getErrorEnum());
        assertEquals(ErrorEnum.CLIENTE_INATIVO.getErrorMessage(), exception.getMessage());
    }

    @Test
    void recursoNaoEncontradoPreservaErro() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException(ErrorEnum.PRODUTO_NAO_ENCONTRADO);

        assertSame(ErrorEnum.PRODUTO_NAO_ENCONTRADO, exception.getErrorEnum());
        assertEquals(ErrorEnum.PRODUTO_NAO_ENCONTRADO.getErrorMessage(), exception.getMessage());
    }

    @Test
    void credenciaisInvalidasTambemUsaContratoBase() {
        CredenciaisInvalidasException exception =
                new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS);

        assertSame(ErrorEnum.CREDENCIAIS_INVALIDAS, exception.getErrorEnum());
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getErrorEnum().getHttpStatus());
    }
}

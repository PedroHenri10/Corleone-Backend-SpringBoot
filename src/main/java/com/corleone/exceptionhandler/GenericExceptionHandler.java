package com.corleone.exceptionhandler;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GenericExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse<?>> handleException(
            Exception ex
    ) {
        return responder(ErrorEnum.ERRO_GENERICO);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse<?>> handleAccessDenied() {
        return responder(ErrorEnum.ACESSO_NEGADO);
    }

    @ExceptionHandler({TypeMismatchException.class, HttpMessageNotReadableException.class,
            ServletRequestBindingException.class})
    public ResponseEntity<ErrorResponse<?>> handleRequestInvalido() {
        return responder(ErrorEnum.REQUEST_INVALIDO);
    }

    private ResponseEntity<ErrorResponse<?>> responder(ErrorEnum error) {
        return ResponseEntity
                .status(error.getHttpStatus())
                .body(
                        ErrorResponse.builder()
                                .codigo(error.getErrorCode())
                                .mensagem(error.getErrorMessage())
                                .build()
                );
    }
}
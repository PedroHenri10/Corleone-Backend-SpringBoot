package com.corleone.mesa.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.repository.MesaRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MesaValidatorNumeroTest {

    private final MesaRepository repository = mock(MesaRepository.class);
    private final MesaValidator validator = new MesaValidator(repository);

    @Test
    void cadastroRecusaNumeroJaUsado() {
        when(repository.existsByNumero(4)).thenReturn(true);

        assertEquals(ErrorEnum.MESA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNumeroDuplicado(4)).getErrorEnum());
        verify(repository).existsByNumero(4);
    }

    @Test
    void cadastroAceitaNumeroLivre() {
        when(repository.existsByNumero(5)).thenReturn(false);

        validator.validarNumeroDuplicado(5);
    }

    @Test
    void atualizacaoRecusaNumeroDeOutraMesa() {
        when(repository.existsByNumeroAndIdNot(4, 10)).thenReturn(true);

        assertEquals(ErrorEnum.MESA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNumeroDuplicado(4, 10)).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaOProprioNumero() {
        when(repository.existsByNumeroAndIdNot(4, 10)).thenReturn(false);

        validator.validarNumeroDuplicado(4, 10);
    }
}

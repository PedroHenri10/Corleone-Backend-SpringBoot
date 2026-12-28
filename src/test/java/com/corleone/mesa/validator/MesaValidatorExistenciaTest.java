package com.corleone.mesa.validator;

import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.repository.MesaRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MesaValidatorExistenciaTest {

    private final MesaRepository repository = mock(MesaRepository.class);
    private final MesaValidator validator = new MesaValidator(repository);

    @Test
    void mesaInexistenteUsaOErroDoProjeto() {
        when(repository.findById(10)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.MESA_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarMesa(10)).getErrorEnum());
    }

    @Test
    void mesaExistenteEDevolvida() {
        Mesa mesa = Mesa.builder().id(10).numero(4).build();
        when(repository.findById(10)).thenReturn(Optional.of(mesa));

        assertSame(mesa, validator.validarMesa(10));
    }
}

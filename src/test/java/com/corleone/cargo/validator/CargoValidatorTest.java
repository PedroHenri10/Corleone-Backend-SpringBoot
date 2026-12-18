package com.corleone.cargo.validator;

import com.corleone.cargo.entity.Cargo;
import com.corleone.cargo.repository.CargoRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CargoValidatorTest {

    private final CargoRepository repository = mock(CargoRepository.class);
    private final CargoValidator validator = new CargoValidator(repository);

    @Test
    void cargoInexistenteUsaOErroDoProjeto() {
        when(repository.findById(4)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CARGO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCargo(4)).getErrorEnum());
    }

    @Test
    void cargoExistenteEDevolvido() {
        Cargo cargo = Cargo.builder().id(4).nome("Gerente").build();
        when(repository.findById(4)).thenReturn(Optional.of(cargo));

        assertSame(cargo, validator.validarCargo(4));
    }

    @Test
    void nomeDuplicadoBloqueiaCadastro() {
        when(repository.existsByNomeIgnoreCase("Gerente")).thenReturn(true);

        assertEquals(ErrorEnum.CARGO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeCadastro("Gerente")).getErrorEnum());
        verify(repository).existsByNomeIgnoreCase("Gerente");
    }

    @Test
    void nomeLivrePodeSerCadastrado() {
        when(repository.existsByNomeIgnoreCase("Atendente")).thenReturn(false);

        validator.validarNomeCadastro("Atendente");
    }

    @Test
    void atualizacaoRecusaNomeDeOutroCargo() {
        when(repository.findByNomeIgnoreCase("Gerente"))
                .thenReturn(Optional.of(Cargo.builder().id(9).nome("Gerente").build()));

        assertEquals(ErrorEnum.CARGO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeAtualizacao(4, "Gerente")).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaProprioNomeENomeLivre() {
        when(repository.findByNomeIgnoreCase("Gerente"))
                .thenReturn(Optional.of(Cargo.builder().id(4).nome("Gerente").build()));
        when(repository.findByNomeIgnoreCase("Atendente")).thenReturn(Optional.empty());

        validator.validarNomeAtualizacao(4, "Gerente");
        validator.validarNomeAtualizacao(4, "Atendente");
    }
}

package com.corleone.ingrediente.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.ingrediente.repository.IngredienteRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IngredienteValidatorTest {

    private final IngredienteRepository repository = mock(IngredienteRepository.class);
    private final IngredienteValidator validator = new IngredienteValidator(repository);

    @Test
    void ingredienteInexistenteUsaOErroDoProjeto() {
        when(repository.findById(3)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.INGREDIENTE_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarIngrediente(3)).getErrorEnum());
    }

    @Test
    void ingredienteExistenteEDevolvido() {
        Ingrediente ingrediente = Ingrediente.builder().id(3).nome("Mussarela").build();
        when(repository.findById(3)).thenReturn(Optional.of(ingrediente));

        assertSame(ingrediente, validator.validarIngrediente(3));
    }

    @Test
    void nomeRepetidoBloqueiaOCadastro() {
        when(repository.existsByNomeIgnoreCase("Mussarela")).thenReturn(true);

        assertEquals(ErrorEnum.INGREDIENTE_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeCadastro("Mussarela")).getErrorEnum());
        verify(repository).existsByNomeIgnoreCase("Mussarela");
    }

    @Test
    void nomeLivrePodeSerCadastrado() {
        when(repository.existsByNomeIgnoreCase("Calabresa")).thenReturn(false);

        validator.validarNomeCadastro("Calabresa");
    }

    @Test
    void atualizacaoRecusaNomeUsadoPorOutroIngrediente() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Mussarela", 3)).thenReturn(true);

        assertEquals(ErrorEnum.INGREDIENTE_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeAtualizacao(3, "Mussarela")).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaOProprioNomeOuNomeLivre() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Mussarela", 3)).thenReturn(false);
        when(repository.existsByNomeIgnoreCaseAndIdNot("Calabresa", 3)).thenReturn(false);

        validator.validarNomeAtualizacao(3, "Mussarela");
        validator.validarNomeAtualizacao(3, "Calabresa");
    }
}

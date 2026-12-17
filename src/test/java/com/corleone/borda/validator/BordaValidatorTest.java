package com.corleone.borda.validator;

import com.corleone.borda.entity.Borda;
import com.corleone.borda.repository.BordaRepository;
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

class BordaValidatorTest {

    private final BordaRepository repository = mock(BordaRepository.class);
    private final BordaValidator validator = new BordaValidator(repository);

    @Test
    void bordaInexistenteUsaOErroDoProjeto() {
        when(repository.findById(4)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.BORDA_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarBorda(4)).getErrorEnum());
    }

    @Test
    void bordaExistenteEDevolvida() {
        Borda borda = Borda.builder().id(4).nome("Catupiry").build();
        when(repository.findById(4)).thenReturn(Optional.of(borda));

        assertSame(borda, validator.validarBorda(4));
    }

    @Test
    void nomeRepetidoBloqueiaOCadastro() {
        when(repository.existsByNomeIgnoreCase("Catupiry")).thenReturn(true);

        assertEquals(ErrorEnum.BORDA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNomeCadastro("Catupiry")).getErrorEnum());
        verify(repository).existsByNomeIgnoreCase("Catupiry");
    }

    @Test
    void nomeLivrePodeSerCadastrado() {
        when(repository.existsByNomeIgnoreCase("Cheddar")).thenReturn(false);

        validator.validarNomeCadastro("Cheddar");
    }

    @Test
    void atualizacaoRecusaNomeUsadoPorOutraBorda() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Catupiry", 4)).thenReturn(true);

        assertEquals(ErrorEnum.BORDA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNomeAtualizacao(4, "Catupiry")).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaOProprioNomeOuNomeLivre() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Catupiry", 4)).thenReturn(false);
        when(repository.existsByNomeIgnoreCaseAndIdNot("Cheddar", 4)).thenReturn(false);

        validator.validarNomeAtualizacao(4, "Catupiry");
        validator.validarNomeAtualizacao(4, "Cheddar");
    }
}

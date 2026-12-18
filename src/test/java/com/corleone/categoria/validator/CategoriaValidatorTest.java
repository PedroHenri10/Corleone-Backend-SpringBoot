package com.corleone.categoria.validator;

import com.corleone.categoria.entity.Categoria;
import com.corleone.categoria.repository.CategoriaRepository;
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

class CategoriaValidatorTest {

    private final CategoriaRepository repository = mock(CategoriaRepository.class);
    private final CategoriaValidator validator = new CategoriaValidator(repository);

    @Test
    void categoriaInexistenteUsaOErroDoProjeto() {
        when(repository.findById(4)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CATEGORIA_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCategoria(4)).getErrorEnum());
    }

    @Test
    void categoriaExistenteEDevolvida() {
        Categoria categoria = Categoria.builder().id(4).catNome("Pizzas").build();
        when(repository.findById(4)).thenReturn(Optional.of(categoria));

        assertSame(categoria, validator.validarCategoria(4));
    }

    @Test
    void nomeDuplicadoBloqueiaCadastro() {
        when(repository.existsByCatNomeIgnoreCase("Pizzas")).thenReturn(true);

        assertEquals(ErrorEnum.CATEGORIA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNomeCadastro("Pizzas")).getErrorEnum());
        verify(repository).existsByCatNomeIgnoreCase("Pizzas");
    }

    @Test
    void nomeLivrePodeSerCadastrado() {
        when(repository.existsByCatNomeIgnoreCase("Bebidas")).thenReturn(false);

        validator.validarNomeCadastro("Bebidas");
    }

    @Test
    void atualizacaoRecusaNomeDeOutraCategoria() {
        when(repository.findByCatNomeIgnoreCase("Pizzas"))
                .thenReturn(Optional.of(Categoria.builder().id(9).catNome("Pizzas").build()));

        assertEquals(ErrorEnum.CATEGORIA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarNomeAtualizacao(4, "Pizzas")).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaProprioNomeENomeLivre() {
        when(repository.findByCatNomeIgnoreCase("Pizzas"))
                .thenReturn(Optional.of(Categoria.builder().id(4).catNome("Pizzas").build()));
        when(repository.findByCatNomeIgnoreCase("Bebidas")).thenReturn(Optional.empty());

        validator.validarNomeAtualizacao(4, "Pizzas");
        validator.validarNomeAtualizacao(4, "Bebidas");
    }
}

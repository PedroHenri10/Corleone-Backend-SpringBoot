package com.corleone.produto.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.produto.dto.ProdutoRequest;
import com.corleone.produto.dto.ProdutoSaborRequest;
import com.corleone.produto.dto.ProdutoTamanhoRequest;
import com.corleone.produto.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProdutoValidatorTest {

    private final ProdutoRepository repository = mock(ProdutoRepository.class);
    private final ProdutoValidator validator = new ProdutoValidator(repository);

    @Test
    void rejeitaCodigoDuplicadoNoCadastro() {
        when(repository.existsByCodigoIgnoreCase("PIZ001")).thenReturn(true);

        assertEquals(ErrorEnum.PRODUTO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarCodigoCadastro("PIZ001")).getErrorEnum());
    }

    @Test
    void rejeitaTamanhoRepetido() {
        var sabor = ProdutoSaborRequest.builder().saborId(1).build();
        var tamanho = ProdutoTamanhoRequest.builder().tamanhoId(1).build();
        var request = ProdutoRequest.builder().sabores(List.of(sabor)).tamanhos(List.of(tamanho, tamanho)).build();

        assertEquals(ErrorEnum.REQUEST_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarVinculos(request)).getErrorEnum());
    }

    @Test
    void aceitaIngredientesOmitidosEIdsIguaisEmCatalogosDiferentes() {
        var sabor = ProdutoSaborRequest.builder().saborId(1).build();
        var tamanho = ProdutoTamanhoRequest.builder().tamanhoId(1).build();
        var request = ProdutoRequest.builder().sabores(List.of(sabor)).tamanhos(List.of(tamanho)).build();

        assertDoesNotThrow(() -> validator.validarVinculos(request));
    }
}

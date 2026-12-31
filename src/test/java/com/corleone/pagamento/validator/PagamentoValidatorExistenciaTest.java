package com.corleone.pagamento.validator;

import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.repository.PagamentoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PagamentoValidatorExistenciaTest {

    private final PagamentoRepository repository = mock(PagamentoRepository.class);
    private final PagamentoValidator validator = new PagamentoValidator(repository);

    @Test
    void pagamentoInexistenteUsaOErroDoProjeto() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarPagamento(1)).getErrorEnum());
    }

    @Test
    void pagamentoExistenteEDevolvido() {
        Pagamento pagamento = Pagamento.builder().id(1).nome("Pix").build();
        when(repository.findById(1)).thenReturn(Optional.of(pagamento));

        assertSame(pagamento, validator.validarPagamento(1));
    }
}

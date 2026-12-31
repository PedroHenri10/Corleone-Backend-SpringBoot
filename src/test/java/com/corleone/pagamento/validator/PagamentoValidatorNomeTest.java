package com.corleone.pagamento.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.repository.PagamentoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PagamentoValidatorNomeTest {

    private final PagamentoRepository repository = mock(PagamentoRepository.class);
    private final PagamentoValidator validator = new PagamentoValidator(repository);

    @Test
    void cadastroRecusaNomeJaUsado() {
        when(repository.existsByNomeIgnoreCase("Pix")).thenReturn(true);

        assertEquals(ErrorEnum.PAGAMENTO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeDuplicado("Pix")).getErrorEnum());
        verify(repository).existsByNomeIgnoreCase("Pix");
    }

    @Test
    void cadastroAceitaNomeLivre() {
        when(repository.existsByNomeIgnoreCase("Dinheiro")).thenReturn(false);

        validator.validarNomeDuplicado("Dinheiro");
    }

    @Test
    void atualizacaoRecusaNomeDeOutroPagamento() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Pix", 1)).thenReturn(true);

        assertEquals(ErrorEnum.PAGAMENTO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarNomeDuplicado("Pix", 1)).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaOProprioNome() {
        when(repository.existsByNomeIgnoreCaseAndIdNot("Pix", 1)).thenReturn(false);

        validator.validarNomeDuplicado("Pix", 1);
    }
}

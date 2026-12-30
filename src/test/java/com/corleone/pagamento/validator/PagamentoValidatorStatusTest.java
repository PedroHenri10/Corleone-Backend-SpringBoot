package com.corleone.pagamento.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.repository.PagamentoRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class PagamentoValidatorStatusTest {

    private final PagamentoValidator validator = new PagamentoValidator(mock(PagamentoRepository.class));

    @Test
    void inativoNaoPodeSerAtualizadoNemDesativado() {
        Pagamento inativo = Pagamento.builder().id(1).ativo(false).build();

        assertEquals(ErrorEnum.PAGAMENTO_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarPodeAtualizar(inativo)).getErrorEnum());
        assertEquals(ErrorEnum.PAGAMENTO_INATIVO, assertThrows(BusinessException.class,
                () -> validator.validarPodeDesativar(inativo)).getErrorEnum());
    }

    @Test
    void ativoNaoPodeSerAtivadoDeNovo() {
        Pagamento ativo = Pagamento.builder().id(1).ativo(true).build();

        assertEquals(ErrorEnum.PAGAMENTO_JA_ATIVO, assertThrows(BusinessException.class,
                () -> validator.validarPodeAtivar(ativo)).getErrorEnum());
    }

    @Test
    void transicoesValidasPassam() {
        Pagamento ativo = Pagamento.builder().id(1).ativo(true).build();
        Pagamento inativo = Pagamento.builder().id(2).ativo(false).build();

        validator.validarPodeAtualizar(ativo);
        validator.validarPodeDesativar(ativo);
        validator.validarPodeAtivar(inativo);
    }
}

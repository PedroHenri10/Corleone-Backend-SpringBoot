package com.corleone.pagamento.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.dto.PagamentoResponse;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.mapper.PagamentoMapper;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pagamento.validator.PagamentoValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceStatusTest {

    @Mock PagamentoRepository repository;
    @Mock PagamentoMapper mapper;
    @Mock PagamentoValidator validator;
    @InjectMocks PagamentoService service;

    @Test
    void ativarMarcaComoAtivo() {
        Pagamento pagamento = Pagamento.builder().id(1).ativo(false).build();
        when(validator.validarPagamento(1)).thenReturn(pagamento);
        when(repository.save(pagamento)).thenReturn(pagamento);
        when(mapper.toResponse(pagamento)).thenReturn(PagamentoResponse.builder().id(1).ativo(true).build());

        service.ativar(1);

        assertEquals(true, pagamento.getAtivo());
        verify(validator).validarPodeAtivar(pagamento);
        verify(repository).save(pagamento);
    }

    @Test
    void desativarMarcaComoInativo() {
        Pagamento pagamento = Pagamento.builder().id(1).ativo(true).build();
        when(validator.validarPagamento(1)).thenReturn(pagamento);
        when(repository.save(pagamento)).thenReturn(pagamento);
        when(mapper.toResponse(pagamento)).thenReturn(PagamentoResponse.builder().id(1).ativo(false).build());

        service.desativar(1);

        assertEquals(false, pagamento.getAtivo());
        verify(validator).validarPodeDesativar(pagamento);
        verify(repository).save(pagamento);
    }

    @Test
    void ativacaoInvalidaNaoGrava() {
        Pagamento pagamento = Pagamento.builder().id(1).ativo(true).build();
        when(validator.validarPagamento(1)).thenReturn(pagamento);
        doThrow(new BusinessException(ErrorEnum.PAGAMENTO_JA_ATIVO)).when(validator).validarPodeAtivar(pagamento);

        assertEquals(ErrorEnum.PAGAMENTO_JA_ATIVO, assertThrows(BusinessException.class,
                () -> service.ativar(1)).getErrorEnum());
        verify(repository, never()).save(any());
    }
}

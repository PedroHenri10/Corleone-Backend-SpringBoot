package com.corleone.pagamento.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.dto.PagamentoRequest;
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
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceCadastroTest {

    @Mock PagamentoRepository repository;
    @Mock PagamentoMapper mapper;
    @Mock PagamentoValidator validator;
    @InjectMocks PagamentoService service;

    @Test
    void criarCortaNomeAtivaEGrava() {
        PagamentoRequest request = PagamentoRequest.builder().nome("  Pix  ").requerTroco(false).build();
        Pagamento entidade = Pagamento.builder().nome("Pix").build();
        PagamentoResponse resposta = PagamentoResponse.builder().id(1).nome("Pix").ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(entidade);
        when(repository.saveAndFlush(entidade)).thenAnswer(invocacao -> {
            Pagamento salva = invocacao.getArgument(0);
            salva.setId(1);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals("Pix", request.getNome());
        assertTrue(entidade.getAtivo());
        verify(validator).validarNomeDuplicado("Pix");
    }

    @Test
    void criarNaoGravaNomeDuplicado() {
        doThrow(new BusinessException(ErrorEnum.PAGAMENTO_JA_CADASTRADO))
                .when(validator).validarNomeDuplicado("Pix");

        assertEquals(ErrorEnum.PAGAMENTO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.criar(PagamentoRequest.builder().nome("Pix").requerTroco(false).build())).getErrorEnum());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void criarConverteViolacaoDeUnicidadeEmErroDeNegocio() {
        PagamentoRequest request = PagamentoRequest.builder().nome("Pix").requerTroco(false).build();
        Pagamento entidade = Pagamento.builder().nome("Pix").build();
        when(mapper.toEntity(request)).thenReturn(entidade);
        when(repository.saveAndFlush(entidade)).thenThrow(new DataIntegrityViolationException("duplicado"));

        assertEquals(ErrorEnum.PAGAMENTO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.criar(request)).getErrorEnum());
    }

    @Test
    void atualizarValidaAtivoENomeAntesDeSalvar() {
        PagamentoRequest request = PagamentoRequest.builder().nome("  Cartão  ").requerTroco(true).build();
        Pagamento existente = Pagamento.builder().id(1).nome("Pix").ativo(true).build();
        PagamentoResponse resposta = PagamentoResponse.builder().id(1).nome("Cartão").build();
        when(validator.validarPagamento(1)).thenReturn(existente);
        when(repository.saveAndFlush(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(1, request));

        assertEquals("Cartão", request.getNome());
        verify(validator).validarPodeAtualizar(existente);
        verify(validator).validarNomeDuplicado("Cartão", 1);
        verify(mapper).updateEntity(existente, request);
    }
}

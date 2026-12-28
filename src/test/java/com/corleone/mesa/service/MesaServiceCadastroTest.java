package com.corleone.mesa.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.mapper.MesaMapper;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.mesa.validator.MesaValidator;
import com.corleone.shared.enums.StatusMesa;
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
class MesaServiceCadastroTest {

    @Mock MesaRepository repository;
    @Mock MesaMapper mapper;
    @Mock MesaValidator validator;
    @InjectMocks MesaService service;

    @Test
    void criarAtivaMesaComoLivreEGrava() {
        MesaRequest request = MesaRequest.builder().numero(4).capacidade(6).build();
        Mesa mesa = Mesa.builder().numero(4).capacidade(6).build();
        MesaResponse resposta = MesaResponse.builder().id(10).numero(4).status(StatusMesa.LIVRE).ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(mesa);
        when(repository.saveAndFlush(mesa)).thenAnswer(invocacao -> {
            Mesa salva = invocacao.getArgument(0);
            salva.setId(10);
            return salva;
        });
        when(mapper.toResponse(mesa)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals(StatusMesa.LIVRE, mesa.getStatus());
        assertTrue(mesa.getAtivo());
        verify(validator).validarNumeroDuplicado(4);
        verify(repository).saveAndFlush(mesa);
    }

    @Test
    void criarNaoGravaNumeroDuplicado() {
        doThrow(new BusinessException(ErrorEnum.MESA_JA_CADASTRADA))
                .when(validator).validarNumeroDuplicado(4);

        assertEquals(ErrorEnum.MESA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.criar(MesaRequest.builder().numero(4).build())).getErrorEnum());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void criarConverteViolacaoDeUnicidadeEmErroDeNegocio() {
        MesaRequest request = MesaRequest.builder().numero(4).build();
        Mesa mesa = Mesa.builder().numero(4).build();
        when(mapper.toEntity(request)).thenReturn(mesa);
        when(repository.saveAndFlush(mesa)).thenThrow(new DataIntegrityViolationException("duplicado"));

        assertEquals(ErrorEnum.MESA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.criar(request)).getErrorEnum());
    }

    @Test
    void atualizarValidaMesaLivreENumeroAntesDeSalvar() {
        MesaRequest request = MesaRequest.builder().numero(5).capacidade(8).build();
        Mesa existente = Mesa.builder().id(10).numero(4).status(StatusMesa.LIVRE).ativo(true).build();
        MesaResponse resposta = MesaResponse.builder().id(10).numero(5).build();
        when(validator.validarMesa(10)).thenReturn(existente);
        when(repository.saveAndFlush(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(10, request));

        verify(validator).validarPodeAtualizar(existente);
        verify(validator).validarNumeroDuplicado(5, 10);
        verify(mapper).updateEntity(existente, request);
    }
}

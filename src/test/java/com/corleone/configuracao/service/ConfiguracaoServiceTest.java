package com.corleone.configuracao.service;

import com.corleone.configuracao.dto.ConfiguracaoRequest;
import com.corleone.configuracao.dto.ConfiguracaoResponse;
import com.corleone.configuracao.dto.ConfiguracaoResumoResponse;
import com.corleone.configuracao.entity.Configuracao;
import com.corleone.configuracao.mapper.ConfiguracaoMapper;
import com.corleone.configuracao.repository.ConfiguracaoRepository;
import com.corleone.configuracao.validator.ConfiguracaoValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfiguracaoServiceTest {

    @Mock ConfiguracaoRepository repository;
    @Mock ConfiguracaoMapper mapper;
    @Mock ConfiguracaoValidator validator;
    @InjectMocks ConfiguracaoService service;

    @Test
    void criarNormalizaChaveERegistraDatas() {
        ConfiguracaoRequest request = request("  taxa_entrega  ");
        Configuracao entidade = Configuracao.builder().chave("TAXA_ENTREGA").valor("5.00").build();
        ConfiguracaoResponse resposta = ConfiguracaoResponse.builder().id(4).chave("TAXA_ENTREGA").build();
        when(mapper.toEntity(request)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            Configuracao salva = invocacao.getArgument(0);
            salva.setId(4);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.criar(request));

        assertEquals("TAXA_ENTREGA", request.getChave());
        assertFalse(entidade.getDataCriacao().isBefore(antes.minusSeconds(5)));
        assertFalse(entidade.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarChaveDuplicada("TAXA_ENTREGA");
    }

    @Test
    void criarNaoSalvaChaveDuplicada() {
        doThrow(new BusinessException(ErrorEnum.CONFIGURACAO_JA_CADASTRADA))
                .when(validator).validarChaveDuplicada("TAXA");

        assertEquals(ErrorEnum.CONFIGURACAO_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.criar(request("TAXA"))).getErrorEnum());
        verify(repository, never()).save(any());
    }

    @Test
    void atualizarNormalizaChaveAtualizaDataEUsaOId() {
        ConfiguracaoRequest request = request("  frete  ");
        Configuracao entidade = Configuracao.builder().id(4).chave("TAXA").build();
        ConfiguracaoResponse resposta = ConfiguracaoResponse.builder().id(4).chave("FRETE").build();
        when(validator.validarConfiguracao(4)).thenReturn(entidade);
        when(repository.save(entidade)).thenReturn(entidade);
        when(mapper.toResponse(entidade)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("FRETE", request.getChave());
        assertFalse(entidade.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarChaveDuplicada("FRETE", 4);
        verify(mapper).updateEntity(entidade, request);
    }

    @Test
    void atualizarNaoSalvaChaveDuplicada() {
        when(validator.validarConfiguracao(4)).thenReturn(Configuracao.builder().id(4).build());
        doThrow(new BusinessException(ErrorEnum.CONFIGURACAO_JA_CADASTRADA))
                .when(validator).validarChaveDuplicada("TAXA", 4);

        assertEquals(ErrorEnum.CONFIGURACAO_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.atualizar(4, request("TAXA"))).getErrorEnum());
        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdEBuscarPorChaveDelegamAoValidador() {
        Configuracao entidade = Configuracao.builder().id(4).chave("TAXA").build();
        ConfiguracaoResponse resposta = ConfiguracaoResponse.builder().id(4).build();
        when(validator.validarConfiguracao(4)).thenReturn(entidade);
        when(validator.validarChave("TAXA")).thenReturn(entidade);
        when(mapper.toResponse(entidade)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(4));
        assertSame(resposta, service.buscarPorChave("TAXA"));
    }

    @Test
    void listarMapeiaTodosOsRegistros() {
        when(repository.findAll()).thenReturn(List.of(Configuracao.builder().id(4).build()));
        when(mapper.toResumoResponse(any(Configuracao.class)))
                .thenReturn(ConfiguracaoResumoResponse.builder().id(4).build());

        assertEquals(4, service.listar().getFirst().getId());
        verify(repository).findAll();
    }

    @Test
    void excluirRemoveAConfiguracaoValidada() {
        Configuracao entidade = Configuracao.builder().id(4).build();
        when(validator.validarConfiguracao(4)).thenReturn(entidade);

        service.excluir(4);

        verify(repository).delete(entidade);
    }

    private static ConfiguracaoRequest request(String chave) {
        return ConfiguracaoRequest.builder().chave(chave).valor("5.00").descricao("Taxa padrão").build();
    }
}

package com.corleone.configuracao.validator;

import com.corleone.configuracao.entity.Configuracao;
import com.corleone.configuracao.repository.ConfiguracaoRepository;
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

class ConfiguracaoValidatorTest {

    private final ConfiguracaoRepository repository = mock(ConfiguracaoRepository.class);
    private final ConfiguracaoValidator validator = new ConfiguracaoValidator(repository);

    @Test
    void configuracaoEChaveInexistentesUsamOErroDoProjeto() {
        when(repository.findById(4)).thenReturn(Optional.empty());
        when(repository.findByChaveIgnoreCase("TAXA")).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CONFIGURACAO_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarConfiguracao(4)).getErrorEnum());
        assertEquals(ErrorEnum.CONFIGURACAO_NAO_ENCONTRADA, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarChave("TAXA")).getErrorEnum());
    }

    @Test
    void registrosExistentesSaoDevolvidos() {
        Configuracao configuracao = Configuracao.builder().id(4).chave("TAXA").build();
        when(repository.findById(4)).thenReturn(Optional.of(configuracao));
        when(repository.findByChaveIgnoreCase("TAXA")).thenReturn(Optional.of(configuracao));

        assertSame(configuracao, validator.validarConfiguracao(4));
        assertSame(configuracao, validator.validarChave("TAXA"));
    }

    @Test
    void chaveDuplicadaBloqueiaCadastro() {
        when(repository.existsByChaveIgnoreCase("TAXA")).thenReturn(true);

        assertEquals(ErrorEnum.CONFIGURACAO_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarChaveDuplicada("TAXA")).getErrorEnum());
        verify(repository).existsByChaveIgnoreCase("TAXA");
    }

    @Test
    void chaveLivrePodeSerCadastrada() {
        when(repository.existsByChaveIgnoreCase("TAXA")).thenReturn(false);

        validator.validarChaveDuplicada("TAXA");
    }

    @Test
    void atualizacaoRecusaChaveDeOutraConfiguracao() {
        when(repository.findByChaveIgnoreCase("TAXA"))
                .thenReturn(Optional.of(Configuracao.builder().id(9).chave("TAXA").build()));

        assertEquals(ErrorEnum.CONFIGURACAO_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> validator.validarChaveDuplicada("TAXA", 4)).getErrorEnum());
    }

    @Test
    void atualizacaoAceitaAPropriaChaveEOpcaoLivre() {
        when(repository.findByChaveIgnoreCase("TAXA"))
                .thenReturn(Optional.of(Configuracao.builder().id(4).chave("TAXA").build()));
        when(repository.findByChaveIgnoreCase("FRETE")).thenReturn(Optional.empty());

        validator.validarChaveDuplicada("TAXA", 4);
        validator.validarChaveDuplicada("FRETE", 4);
    }
}

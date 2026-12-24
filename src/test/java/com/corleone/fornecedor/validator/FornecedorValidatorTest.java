package com.corleone.fornecedor.validator;

import com.corleone.endereco.entity.Endereco;
import com.corleone.endereco.repository.EnderecoRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.entity.Fornecedor;
import com.corleone.fornecedor.repository.FornecedorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FornecedorValidatorTest {

    @Mock FornecedorRepository fornecedorRepository;
    @Mock EnderecoRepository enderecoRepository;
    @InjectMocks FornecedorValidator validator;

    @Test
    void validaFornecedorEEnderecoExistentes() {
        Fornecedor fornecedor = Fornecedor.builder().id(1).build();
        Endereco endereco = Endereco.builder().id(2).build();
        when(fornecedorRepository.findById(1)).thenReturn(Optional.of(fornecedor));
        when(enderecoRepository.findById(2)).thenReturn(Optional.of(endereco));

        assertSame(fornecedor, validator.validarFornecedor(1));
        assertSame(endereco, validator.validarEndereco(2));
    }

    @Test
    void fornecedorOuEnderecoInexistenteLancaErroEspecifico() {
        when(fornecedorRepository.findById(1)).thenReturn(Optional.empty());
        when(enderecoRepository.findById(2)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.FORNECEDOR_NAO_ENCONTRADO,
                assertThrows(ResourceNotFoundException.class, () -> validator.validarFornecedor(1)).getErrorEnum());
        assertEquals(ErrorEnum.ENDERECO_NAO_ENCONTRADO,
                assertThrows(ResourceNotFoundException.class, () -> validator.validarEndereco(2)).getErrorEnum());
    }

    @Test
    void cnpjDeCadastroDeveTerQuatorzeDigitosEserUnico() {
        String cnpj = "12345678000190";
        when(fornecedorRepository.existsByForCnpj(cnpj)).thenReturn(false);

        validator.validarCnpjCadastro(cnpj);

        verify(fornecedorRepository).existsByForCnpj(cnpj);
    }

    @Test
    void cnpjInvalidoOuDuplicadoFalha() {
        assertEquals(ErrorEnum.REQUEST_INVALIDO,
                assertThrows(BusinessException.class,
                        () -> validator.validarCnpjCadastro("123")).getErrorEnum());

        when(fornecedorRepository.existsByForCnpj("12345678000190")).thenReturn(true);
        assertEquals(ErrorEnum.CNPJ_JA_CADASTRADO,
                assertThrows(BusinessException.class,
                        () -> validator.validarCnpjCadastro("12345678000190")).getErrorEnum());
    }

    @Test
    void emailDuplicadoFalhaNoCadastroEAtualizacaoIgnoraOProprioFornecedor() {
        when(fornecedorRepository.existsByForEmailIgnoreCase("a@empresa.com")).thenReturn(true);
        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO,
                assertThrows(BusinessException.class,
                        () -> validator.validarEmailCadastro("a@empresa.com")).getErrorEnum());

        Fornecedor proprio = Fornecedor.builder().id(5).build();
        when(fornecedorRepository.findByForEmailIgnoreCase("a@empresa.com"))
                .thenReturn(Optional.of(proprio));
        validator.validarEmailAtualizacao(5, "a@empresa.com");
        verify(fornecedorRepository, never()).existsByForEmailIgnoreCase("a@empresa.com");
    }

    @Test
    void cnpjEEmailDeOutroFornecedorNaoPodemSerRepetidosNaAtualizacao() {
        Fornecedor outro = Fornecedor.builder().id(6).build();
        when(fornecedorRepository.findByForCnpj("12345678000190")).thenReturn(Optional.of(outro));
        when(fornecedorRepository.findByForEmailIgnoreCase("a@empresa.com")).thenReturn(Optional.of(outro));

        assertEquals(ErrorEnum.CNPJ_JA_CADASTRADO,
                assertThrows(BusinessException.class,
                        () -> validator.validarCnpjAtualizacao(5, "12345678000190")).getErrorEnum());
        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO,
                assertThrows(BusinessException.class,
                        () -> validator.validarEmailAtualizacao(5, "a@empresa.com")).getErrorEnum());
    }
}

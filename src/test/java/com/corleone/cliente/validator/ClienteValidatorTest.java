package com.corleone.cliente.validator;

import com.corleone.cliente.entity.Cliente;
import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.endereco.entity.Endereco;
import com.corleone.endereco.validator.EnderecoValidator;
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

class ClienteValidatorTest {

    private final ClienteRepository repository = mock(ClienteRepository.class);
    private final EnderecoValidator enderecoValidator = mock(EnderecoValidator.class);
    private final ClienteValidator validator = new ClienteValidator(repository, enderecoValidator);

    @Test
    void clienteInexistenteUsaOErroDoProjeto() {
        when(repository.findById(4)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CLIENTE_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCliente(4)).getErrorEnum());
    }

    @Test
    void clienteExistenteEDevolvido() {
        Cliente cliente = Cliente.builder().id(4).nome("Ana").build();
        when(repository.findById(4)).thenReturn(Optional.of(cliente));

        assertSame(cliente, validator.validarCliente(4));
    }

    @Test
    void emailDuplicadoBloqueiaCadastro() {
        when(repository.existsByEmail("ana@email.com")).thenReturn(true);

        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarEmailCadastro("ana@email.com")).getErrorEnum());
        verify(repository).existsByEmail("ana@email.com");
    }

    @Test
    void emailLivrePodeSerCadastrado() {
        when(repository.existsByEmail("ana@email.com")).thenReturn(false);

        validator.validarEmailCadastro("ana@email.com");
    }

    @Test
    void atualizacaoRecusaEmailDeOutroCliente() {
        when(repository.existsByEmailAndIdNot("ana@email.com", 4)).thenReturn(true);

        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> validator.validarEmailAtualizacao(4, "ana@email.com")).getErrorEnum());
    }

    @Test
    void enderecoEValidadoPeloValidadorEspecializado() {
        Endereco endereco = Endereco.builder().id(8).build();
        when(enderecoValidator.validarEndereco(8)).thenReturn(endereco);

        assertSame(endereco, validator.validarEndereco(8));
        verify(enderecoValidator).validarEndereco(8);
    }
}

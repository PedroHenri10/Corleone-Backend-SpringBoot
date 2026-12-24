package com.corleone.endereco.validator;

import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.endereco.entity.Endereco;
import com.corleone.endereco.repository.EnderecoRepository;
import com.corleone.entrega.repository.EntregaRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.repository.FornecedorRepository;
import com.corleone.funcionario.repository.FuncionarioRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnderecoValidatorTest {

    private final EnderecoRepository enderecoRepository = mock(EnderecoRepository.class);
    private final ClienteRepository clienteRepository = mock(ClienteRepository.class);
    private final FuncionarioRepository funcionarioRepository = mock(FuncionarioRepository.class);
    private final FornecedorRepository fornecedorRepository = mock(FornecedorRepository.class);
    private final EntregaRepository entregaRepository = mock(EntregaRepository.class);
    private final EnderecoValidator validator = new EnderecoValidator(
            enderecoRepository, clienteRepository, funcionarioRepository, fornecedorRepository, entregaRepository);

    @Test
    void enderecoInexistenteUsaOErroDoProjeto() {
        when(enderecoRepository.findById(4)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.ENDERECO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarEndereco(4)).getErrorEnum());
    }

    @Test
    void enderecoExistenteEDevolvido() {
        Endereco endereco = Endereco.builder().id(4).endCidade("Campinas").build();
        when(enderecoRepository.findById(4)).thenReturn(Optional.of(endereco));

        assertSame(endereco, validator.validarEndereco(4));
    }

    @Test
    void enderecoVinculadoNaoPodeSerExcluido() {
        when(clienteRepository.existsByEnderecoId(4)).thenReturn(true);

        assertEquals(ErrorEnum.ENDERECO_EM_USO, assertThrows(BusinessException.class,
                () -> validator.validarEnderecoSemVinculo(4)).getErrorEnum());
    }

    @Test
    void enderecoVinculadoAFuncionarioFornecedorOuEntregaTambemNaoPodeSerExcluido() {
        when(clienteRepository.existsByEnderecoId(4)).thenReturn(false);
        when(funcionarioRepository.existsByEndereco_Id(4)).thenReturn(false);
        when(fornecedorRepository.existsByEndereco_Id(4)).thenReturn(true);

        assertEquals(ErrorEnum.ENDERECO_EM_USO, assertThrows(BusinessException.class,
                () -> validator.validarEnderecoSemVinculo(4)).getErrorEnum());

        when(fornecedorRepository.existsByEndereco_Id(4)).thenReturn(false);
        when(entregaRepository.existsByEndereco_Id(4)).thenReturn(true);
        assertEquals(ErrorEnum.ENDERECO_EM_USO, assertThrows(BusinessException.class,
                () -> validator.validarEnderecoSemVinculo(4)).getErrorEnum());
    }

    @Test
    void enderecoSemVinculosPodeSerExcluido() {
        when(clienteRepository.existsByEnderecoId(4)).thenReturn(false);
        when(funcionarioRepository.existsByEndereco_Id(4)).thenReturn(false);
        when(fornecedorRepository.existsByEndereco_Id(4)).thenReturn(false);
        when(entregaRepository.existsByEndereco_Id(4)).thenReturn(false);

        validator.validarEnderecoSemVinculo(4);

        verify(entregaRepository).existsByEndereco_Id(4);
    }
}

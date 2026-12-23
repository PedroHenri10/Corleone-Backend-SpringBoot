package com.corleone.endereco.service;

import com.corleone.endereco.dto.EnderecoRequest;
import com.corleone.endereco.dto.EnderecoResponse;
import com.corleone.endereco.dto.EnderecoResumoResponse;
import com.corleone.endereco.entity.Endereco;
import com.corleone.endereco.mapper.EnderecoMapper;
import com.corleone.endereco.repository.EnderecoRepository;
import com.corleone.endereco.validator.EnderecoValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTest {

    @Mock EnderecoRepository repository;
    @Mock EnderecoMapper mapper;
    @Mock EnderecoValidator validator;
    @InjectMocks EnderecoService service;

    @Test
    void criarNormalizaCidadeBairroEstadoELogradouro() {
        EnderecoRequest request = request("  Rua A  ", "  Centro  ", "  Campinas  ", " sp ");
        Endereco endereco = Endereco.builder().endCidade("Campinas").endEstado("SP").build();
        EnderecoResponse resposta = EnderecoResponse.builder().id(4).estado("SP").build();
        when(mapper.toEntity(request)).thenReturn(endereco);
        when(repository.save(endereco)).thenReturn(endereco);
        when(mapper.toResponse(endereco)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals("Rua A", request.getLogradouro());
        assertEquals("Centro", request.getBairro());
        assertEquals("Campinas", request.getCidade());
        assertEquals("SP", request.getEstado());
        verify(repository).save(endereco);
    }

    @Test
    void atualizarValidaIdNormalizaCamposEAtualizaEntidade() {
        EnderecoRequest request = request(" Rua B ", " Jardim ", " São Paulo ", " rj ");
        Endereco endereco = Endereco.builder().id(4).build();
        EnderecoResponse resposta = EnderecoResponse.builder().id(4).build();
        when(validator.validarEndereco(4)).thenReturn(endereco);
        when(repository.save(endereco)).thenReturn(endereco);
        when(mapper.toResponse(endereco)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("Rua B", request.getLogradouro());
        assertEquals("Jardim", request.getBairro());
        assertEquals("São Paulo", request.getCidade());
        assertEquals("RJ", request.getEstado());
        verify(mapper).updateEntity(endereco, request);
    }

    @Test
    void buscarEListarDelegamAoRepositorioEMapper() {
        Endereco endereco = Endereco.builder().id(4).build();
        when(validator.validarEndereco(4)).thenReturn(endereco);
        when(mapper.toResponse(endereco)).thenReturn(EnderecoResponse.builder().id(4).build());
        when(repository.findAll()).thenReturn(List.of(endereco));
        when(mapper.toResumoResponse(endereco)).thenReturn(EnderecoResumoResponse.builder().id(4).build());

        assertEquals(4, service.buscarPorId(4).getId());
        assertEquals(4, service.listar().getFirst().getId());
    }

    @Test
    void excluirValidaExistenciaVinculoEApaga() {
        Endereco endereco = Endereco.builder().id(4).build();
        when(validator.validarEndereco(4)).thenReturn(endereco);

        service.excluir(4);

        verify(validator).validarEnderecoSemVinculo(4);
        verify(repository).delete(endereco);
    }

    @Test
    void excluirNaoApagaEnderecoEmUso() {
        Endereco endereco = Endereco.builder().id(4).build();
        when(validator.validarEndereco(4)).thenReturn(endereco);
        doThrow(new BusinessException(ErrorEnum.ENDERECO_EM_USO))
                .when(validator).validarEnderecoSemVinculo(4);

        assertEquals(ErrorEnum.ENDERECO_EM_USO, assertThrows(BusinessException.class,
                () -> service.excluir(4)).getErrorEnum());
        verify(repository, never()).delete(any());
    }

    private static EnderecoRequest request(String logradouro, String bairro, String cidade, String estado) {
        return EnderecoRequest.builder()
                .logradouro(logradouro).numero(10).complemento("Apto 2")
                .bairro(bairro).cidade(cidade).estado(estado).build();
    }
}

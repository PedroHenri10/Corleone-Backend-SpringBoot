package com.corleone.fornecedor.service;

import com.corleone.endereco.entity.Endereco;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.dto.*;
import com.corleone.fornecedor.entity.Fornecedor;
import com.corleone.fornecedor.mapper.FornecedorMapper;
import com.corleone.fornecedor.repository.FornecedorRepository;
import com.corleone.fornecedor.validator.FornecedorValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FornecedorServiceTest {

    @Mock FornecedorRepository repository;
    @Mock FornecedorMapper mapper;
    @Mock FornecedorValidator validator;
    @InjectMocks FornecedorService service;

    @Test
    void criarNormalizaDadosValidaEnderecoEAtivaFornecedor() {
        FornecedorRequest request = request("  Distribuidora Alfa  ", " CONTATO@ALFA.COM ");
        Endereco endereco = Endereco.builder().id(2).build();
        Fornecedor fornecedor = Fornecedor.builder().build();
        FornecedorResponse resposta = FornecedorResponse.builder().id(4).ativo(true).build();
        when(validator.validarEndereco(2)).thenReturn(endereco);
        when(mapper.toEntity(request, endereco)).thenReturn(fornecedor);
        when(repository.save(fornecedor)).thenReturn(fornecedor);
        when(mapper.toResponse(fornecedor)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals("Distribuidora Alfa", request.getNome());
        assertEquals("contato@alfa.com", request.getEmail());
        assertEquals("12345678000190", request.getCnpj());
        assertEquals(Boolean.TRUE, fornecedor.getForAtivo());
        verify(validator).validarCnpjCadastro("12345678000190");
        verify(validator).validarEmailCadastro("contato@alfa.com");
        verify(repository).save(fornecedor);
    }

    @Test
    void atualizarNormalizaValidaEUsaEnderecoNovo() {
        FornecedorRequest request = request(" Novo Nome ", " NOVO@ALFA.COM ");
        request.setEnderecoId(3);
        Fornecedor fornecedor = Fornecedor.builder().id(4).build();
        Endereco endereco = Endereco.builder().id(3).build();
        FornecedorResponse resposta = FornecedorResponse.builder().id(4).build();
        when(validator.validarFornecedor(4)).thenReturn(fornecedor);
        when(validator.validarEndereco(3)).thenReturn(endereco);
        when(repository.save(fornecedor)).thenReturn(fornecedor);
        when(mapper.toResponse(fornecedor)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("Novo Nome", request.getNome());
        assertEquals("novo@alfa.com", request.getEmail());
        verify(validator).validarCnpjAtualizacao(4, "12345678000190");
        verify(validator).validarEmailAtualizacao(4, "novo@alfa.com");
        verify(mapper).updateEntity(fornecedor, request, endereco);
        verify(repository).save(fornecedor);
    }

    @Test
    void erroDeCnpjDuplicadoInterrompeCriacaoAntesDoRepositorio() {
        FornecedorRequest request = request("Alfa", "contato@alfa.com");
        doThrow(new BusinessException(ErrorEnum.CNPJ_JA_CADASTRADO))
                .when(validator).validarCnpjCadastro("12345678000190");

        assertEquals(ErrorEnum.CNPJ_JA_CADASTRADO,
                assertThrows(BusinessException.class, () -> service.criar(request)).getErrorEnum());
        verify(validator, never()).validarEndereco(any());
        verify(repository, never()).save(any());
    }

    @Test
    void buscarEListarDelegamAoValidadorRepositorioEMapper() {
        Fornecedor fornecedor = Fornecedor.builder().id(4).build();
        when(validator.validarFornecedor(4)).thenReturn(fornecedor);
        when(mapper.toResponse(fornecedor)).thenReturn(FornecedorResponse.builder().id(4).build());
        when(repository.findAll(any(Specification.class), eq(PageRequest.of(0, 10))))
                .thenReturn(new PageImpl<>(List.of(fornecedor)));
        when(mapper.toResumoResponse(fornecedor))
                .thenReturn(FornecedorResumoResponse.builder().id(4).build());

        assertEquals(4, service.buscarPorId(4).getId());
        Page<FornecedorResumoResponse> pagina = service.listar(new FornecedorFiltro(), PageRequest.of(0, 10));

        assertEquals(4, pagina.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(PageRequest.of(0, 10)));
    }

    @Test
    void desativarAlteraStatusEGravaFornecedor() {
        Fornecedor fornecedor = Fornecedor.builder().id(4).forAtivo(true).build();
        when(validator.validarFornecedor(4)).thenReturn(fornecedor);

        service.desativar(4);

        assertEquals(Boolean.FALSE, fornecedor.getForAtivo());
        verify(repository).save(fornecedor);
    }

    @Test
    void desativarFornecedorInativoNaoGravaNovamente() {
        Fornecedor fornecedor = Fornecedor.builder().id(4).forAtivo(false).build();
        when(validator.validarFornecedor(4)).thenReturn(fornecedor);

        assertEquals(ErrorEnum.FORNECEDOR_INATIVO,
                assertThrows(BusinessException.class, () -> service.desativar(4)).getErrorEnum());
        verify(repository, never()).save(any());
    }

    private static FornecedorRequest request(String nome, String email) {
        return FornecedorRequest.builder().nome(nome).nomeFantasia(" Alfa ")
                .cnpj("12.345.678/0001-90").telefone(" (19)99999-9999 ")
                .email(email).contatoResponsavel(" Ana ").enderecoId(2).build();
    }
}

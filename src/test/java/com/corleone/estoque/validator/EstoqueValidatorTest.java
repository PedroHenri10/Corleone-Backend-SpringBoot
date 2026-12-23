package com.corleone.estoque.validator;

import com.corleone.estoque.entity.EstoqueAtual;
import com.corleone.estoque.repository.EstoqueAtualRepository;
import com.corleone.estoque.repository.EstoqueRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.validator.FuncionarioValidator;
import com.corleone.produto.entity.Produto;
import com.corleone.produto.validator.ProdutoValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstoqueValidatorTest {

    @Mock ProdutoValidator produtoValidator;
    @Mock FuncionarioValidator funcionarioValidator;
    @Mock EstoqueAtualRepository estoqueAtualRepository;
    @Mock EstoqueRepository estoqueRepository;
    @InjectMocks EstoqueValidator validator;

    @Test
    void produtoInativoNaoPodeMovimentar() {
        Produto produto = Produto.builder().id(1).ativo(false).build();
        when(produtoValidator.validarProduto(1)).thenReturn(produto);

        assertEquals(ErrorEnum.PRODUTO_INATIVO,
                assertThrows(BusinessException.class, () -> validator.validarProdutoAtivo(1)).getErrorEnum());
    }

    @Test
    void funcionarioInativoNaoPodeMovimentar() {
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(false).build();
        when(funcionarioValidator.validarFuncionario(2)).thenReturn(funcionario);

        assertEquals(ErrorEnum.FUNCIONARIO_INATIVO,
                assertThrows(BusinessException.class, () -> validator.validarFuncionarioAtivo(2)).getErrorEnum());
    }

    @Test
    void buscaEstoqueAtualExistenteSemCriarOutro() {
        Produto produto = Produto.builder().id(1).build();
        EstoqueAtual atual = EstoqueAtual.builder().id(4).produto(produto).build();
        when(estoqueAtualRepository.findByProdutoIdForUpdate(1)).thenReturn(Optional.of(atual));

        assertSame(atual, validator.buscarOuCriarEstoqueAtual(produto));
        verify(estoqueAtualRepository, never()).saveAndFlush(any());
    }

    @Test
    void criaEstoqueAtualComQuantidadeZeroQuandoNaoExiste() {
        Produto produto = Produto.builder().id(1).build();
        when(estoqueAtualRepository.findByProdutoIdForUpdate(1)).thenReturn(Optional.empty());
        when(estoqueAtualRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));

        EstoqueAtual resultado = validator.buscarOuCriarEstoqueAtual(produto);

        assertSame(produto, resultado.getProduto());
        assertEquals(0, resultado.getQuantidade().signum());
        verify(estoqueAtualRepository).saveAndFlush(any());
    }

    @Test
    void conflitoAoCriarBuscaRegistroCriadoPorOutraTransacao() {
        Produto produto = Produto.builder().id(1).build();
        EstoqueAtual existente = EstoqueAtual.builder().id(4).produto(produto).build();
        when(estoqueAtualRepository.findByProdutoIdForUpdate(1))
                .thenReturn(Optional.empty(), Optional.of(existente));
        when(estoqueAtualRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("duplicado"));

        assertSame(existente, validator.buscarOuCriarEstoqueAtual(produto));
    }

    @Test
    void estoqueInexistenteLancaErroDeRecurso() {
        when(estoqueRepository.findById(99)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.ESTOQUE_NAO_ENCONTRADO,
                assertThrows(ResourceNotFoundException.class, () -> validator.validarEstoque(99)).getErrorEnum());
    }
}

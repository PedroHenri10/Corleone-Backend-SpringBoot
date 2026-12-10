package com.corleone.estoque.validator;

import com.corleone.estoque.entity.Estoque;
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
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class EstoqueValidator {

    private final ProdutoValidator produtoValidator;
    private final FuncionarioValidator funcionarioValidator;
    private final EstoqueAtualRepository estoqueAtualRepository;
    private final EstoqueRepository estoqueRepository;

    public Produto validarProduto(Integer id) {
        return produtoValidator.validarProduto(id);
    }

    public Produto validarProdutoAtivo(Integer id) {
        Produto produto = validarProduto(id);
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BusinessException(ErrorEnum.PRODUTO_INATIVO);
        }
        return produto;
    }

    public Funcionario validarFuncionario(Integer id) {
        return funcionarioValidator.validarFuncionario(id);
    }

    public Funcionario validarFuncionarioAtivo(Integer id) {
        Funcionario funcionario = validarFuncionario(id);
        if (!Boolean.TRUE.equals(funcionario.getFunAtivo())) {
            throw new BusinessException(ErrorEnum.FUNCIONARIO_INATIVO);
        }
        return funcionario;
    }

    public EstoqueAtual buscarOuCriarEstoqueAtual(Produto produto) {
        return estoqueAtualRepository.findByProdutoIdForUpdate(produto.getId())
                .orElseGet(() -> criarEstoqueAtual(produto));
    }

    public Estoque validarEstoque(Integer id) {
        return estoqueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.ESTOQUE_NAO_ENCONTRADO));
    }

    private EstoqueAtual criarEstoqueAtual(Produto produto) {
        EstoqueAtual novo = EstoqueAtual.builder()
                .produto(produto)
                .quantidade(BigDecimal.ZERO)
                .dataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE))
                .build();
        try {
            return estoqueAtualRepository.saveAndFlush(novo);
        } catch (DataIntegrityViolationException ex) {
            return estoqueAtualRepository.findByProdutoIdForUpdate(produto.getId())
                    .orElseThrow(() -> ex);
        }
    }
}

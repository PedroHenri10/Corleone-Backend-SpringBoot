package com.corleone.estoque.validator;

import com.corleone.estoque.entity.EstoqueIngrediente;
import com.corleone.estoque.entity.MovimentoIngrediente;
import com.corleone.estoque.repository.EstoqueIngredienteRepository;
import com.corleone.estoque.repository.MovimentoIngredienteRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.validator.FuncionarioValidator;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.ingrediente.validator.IngredienteValidator;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class MovimentoIngredienteValidator {

    private final IngredienteValidator ingredienteValidator;
    private final FuncionarioValidator funcionarioValidator;
    private final EstoqueIngredienteRepository estoqueIngredienteRepository;
    private final MovimentoIngredienteRepository movimentoIngredienteRepository;

    public Ingrediente validarIngrediente(Integer id) {
        return ingredienteValidator.validarIngrediente(id);
    }

    public Ingrediente validarIngredienteAtivo(Integer id) {
        Ingrediente ingrediente = validarIngrediente(id);
        if (!Boolean.TRUE.equals(ingrediente.getAtivo())) {
            throw new BusinessException(ErrorEnum.INGREDIENTE_INATIVO);
        }
        return ingrediente;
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

    public EstoqueIngrediente buscarOuCriarEstoque(Ingrediente ingrediente) {
        return estoqueIngredienteRepository.findByIngredienteIdForUpdate(ingrediente.getId())
                .orElseGet(() -> criarEstoque(ingrediente));
    }

    public MovimentoIngrediente validarMovimentacao(Integer id) {
        return movimentoIngredienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.MOVIMENTO_INGREDIENTE_NAO_ENCONTRADO));
    }

    private EstoqueIngrediente criarEstoque(Ingrediente ingrediente) {
        EstoqueIngrediente novo = EstoqueIngrediente.builder()
                .ingrediente(ingrediente)
                .quantidade(BigDecimal.ZERO)
                .dataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE))
                .build();
        try {
            return estoqueIngredienteRepository.saveAndFlush(novo);
        } catch (DataIntegrityViolationException ex) {
            return estoqueIngredienteRepository.findByIngredienteIdForUpdate(ingrediente.getId())
                    .orElseThrow(() -> ex);
        }
    }
}

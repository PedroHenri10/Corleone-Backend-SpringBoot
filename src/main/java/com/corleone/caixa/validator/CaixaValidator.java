package com.corleone.caixa.validator;

import com.corleone.caixa.entity.Caixa;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.caixa.repository.CaixaRepository;
import com.corleone.caixa.repository.LancamentoCaixaRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.shared.enums.StatusCaixa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class CaixaValidator {
    private final CaixaRepository repository;
    private final FuncionarioRepository funcionarioRepository;
    private final LancamentoCaixaRepository lancamentoRepository;

    public Caixa validarCaixa(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.CAIXA_NAO_ENCONTRADO));
    }

    public Funcionario validarFuncionario(Integer id) {
        return funcionarioRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(
                                ErrorEnum.FUNCIONARIO_NAO_ENCONTRADO));
    }

    public void validarFuncionarioSemCaixaAberto(Integer funcionarioId) {
        if (repository.existsByFuncionario_FunIdAndStatus(funcionarioId, StatusCaixa.ABERTO)) {
            throw new BusinessException(ErrorEnum.CAIXA_JA_ABERTO);
        }
    }

    public void validarCaixaAberto(Caixa caixa) {
        if (!StatusCaixa.ABERTO.equals(caixa.getStatus())) {
            throw new BusinessException(ErrorEnum.CAIXA_NAO_ABERTO);
        }
    }

    public void validarCaixaFechado(Caixa caixa) {
        if (StatusCaixa.FECHADO.equals(caixa.getStatus())) {
            throw new BusinessException(ErrorEnum.CAIXA_JA_FECHADO);
        }
    }

    public void validarValorAbertura(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorEnum.VALOR_ABERTURA_INVALIDO);
        }
    }

    public void validarValorFechamento(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(ErrorEnum.VALOR_FECHAMENTO_INVALIDO);
        }
    }

    public void validarLancamentoPermitido(Caixa caixa) {
        validarCaixaAberto(caixa);
    }

    public LancamentoCaixa validarLancamento(Integer id) {
        return lancamentoRepository.findById(id).orElseThrow(() ->
                        new ResourceNotFoundException(ErrorEnum.LANCAMENTO_CAIXA_NAO_ENCONTRADO));
    }

    public void validarLancamentoPertenceAoCaixa(LancamentoCaixa lancamento, Integer caixaId
    ) {
        if (lancamento.getCaixa() == null || !lancamento.getCaixa().getId().equals(caixaId)) {

            throw new BusinessException(ErrorEnum.LANCAMENTO_CAIXA_INVALIDO);
        }
    }
}

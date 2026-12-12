package com.corleone.promocao.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.produto.entity.Produto;
import com.corleone.produto.repository.ProdutoRepository;
import com.corleone.promocao.entity.Promocao;
import com.corleone.promocao.repository.PromocaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class PromocaoValidator {

    private final PromocaoRepository repository;
    private final ProdutoRepository produtoRepository;

    public Promocao validarPromocao(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.PROMOCAO_NAO_ENCONTRADA));
    }

    public Produto validarProduto(Integer id) {
        return produtoRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.PRODUTO_NAO_ENCONTRADO));
    }

    public Produto validarProdutoAtivo(Integer id) {
        Produto produto = validarProduto(id);
        if (!Boolean.TRUE.equals(produto.getAtivo())) {
            throw new BusinessException(ErrorEnum.PRODUTO_INATIVO);
        }
        return produto;
    }

    public void validarProdutoJaPromocionado(Integer produtoId) {
        if (repository.existsByProdutoId(produtoId)) {
            throw new BusinessException(ErrorEnum.PRODUTO_JA_EM_PROMOCAO);
        }
    }

    public void validarPercentual(BigDecimal percentual) {
        if (percentual == null || percentual.compareTo(BigDecimal.ZERO) <= 0 || percentual.compareTo(new BigDecimal("100")) > 0) {

            throw new BusinessException(ErrorEnum.PERCENTUAL_PROMOCAO_INVALIDO);
        }
    }

    public void validarPeriodo(LocalDateTime dataInicio, LocalDateTime dataFim) {

        if (dataInicio == null || dataFim == null || !dataFim.isAfter(dataInicio)) {

            throw new BusinessException(ErrorEnum.PERIODO_PROMOCAO_INVALIDO);
        }
    }

    public void validarPromocaoAtiva(Promocao promocao) {
        if (!Boolean.TRUE.equals(promocao.getAtiva())) {
            throw new BusinessException(ErrorEnum.PROMOCAO_INATIVA);
        }
    }

    public void validarPeriodoVigente(Promocao promocao, LocalDateTime agora) {

        if (promocao.getDataInicio() == null || promocao.getDataFim() == null || agora.isBefore(promocao.getDataInicio())
                || agora.isAfter(promocao.getDataFim())) {

            throw new BusinessException(ErrorEnum.PROMOCAO_FORA_DA_VIGENCIA);
        }
    }

}

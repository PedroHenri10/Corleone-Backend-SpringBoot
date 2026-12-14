package com.corleone.cupom.service;

import com.corleone.cupom.dto.CupomFilter;
import com.corleone.cupom.dto.CupomRequest;
import com.corleone.cupom.dto.CupomResponse;
import com.corleone.cupom.dto.CupomResumoResponse;
import com.corleone.cupom.entity.Cupom;
import com.corleone.cupom.mapper.CupomMapper;
import com.corleone.cupom.repository.CupomRepository;
import com.corleone.cupom.specification.CupomSpecification;
import com.corleone.cupom.validator.CupomValidator;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CupomService {
    private final CupomRepository repository;
    private final CupomMapper mapper;
    private final CupomValidator validator;

    public CupomResponse criar(CupomRequest request) {

        request.setCodigo(request.getCodigo().trim().toUpperCase());

        validator.validarCodigoDuplicado(request.getCodigo());

        validator.validarPeriodo(request.getDataInicio(), request.getDataFim());

        validator.validarValorMinimo(request.getValorMinimo());

        Cupom cupom = mapper.toEntity(request);

        cupom.setDataCriacao(LocalDateTime.now(DateUtils.BR_ZONE));

        cupom = repository.save(cupom);

        return mapper.toResponse(cupom);
    }

    public CupomResponse atualizar(Integer id, CupomRequest request) {

        request.setCodigo(request.getCodigo().trim().toUpperCase());

        Cupom cupom = validator.validarCupom(id);

        validator.validarCupomAtivo(cupom);

        validator.validarCodigoDuplicado(request.getCodigo(), id);

        var dataInicio = request.getDataInicio() != null ? request.getDataInicio() : cupom.getDataInicio();
        var dataFim = request.getDataFim() != null ? request.getDataFim() : cupom.getDataFim();
        validator.validarPeriodo(dataInicio, dataFim);

        validator.validarValorMinimo(request.getValorMinimo());

        mapper.updateEntity(cupom, request);

        cupom = repository.save(cupom);

        return mapper.toResponse(cupom);
    }

    @Transactional(readOnly = true)
    public CupomResponse buscarPorId(Integer id) {

        Cupom cupom = validator.validarCupom(id);

        return mapper.toResponse(cupom);
    }

    @Transactional(readOnly = true)
    public Page<CupomResumoResponse> listar(CupomFilter filter, Pageable pageable) {

        if (filter.getAtivo() == null) {
            return repository.findAll(
                    Specification
                            .where(CupomSpecification.somenteAtivos())
                            .and(CupomSpecification.filtro(filter)),
                    pageable
            ).map(mapper::toResumoResponse);
        }

        return repository.findAll(CupomSpecification.filtro(filter), pageable)
                .map(mapper::toResumoResponse);
    }


    public void desativar(Integer id) {

        Cupom cupom = validator.validarCupom(id);

        validator.validarCupomAtivo(cupom);

        cupom.setAtivo(false);

        repository.save(cupom);
    }
}

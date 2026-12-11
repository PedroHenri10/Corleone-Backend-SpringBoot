package com.corleone.sabor.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.sabor.dto.*;
import com.corleone.sabor.entity.Sabor;
import com.corleone.sabor.mapper.SaborMapper;
import com.corleone.sabor.repository.SaborRepository;
import com.corleone.sabor.specification.SaborSpecification;
import com.corleone.sabor.validator.SaborValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SaborService {

    private final SaborRepository repository;
    private final SaborMapper mapper;
    private final SaborValidator validator;

    public SaborResponse criar(SaborRequest request) {

        String nome = request.getNome().trim();
        validator.validarNomeCadastro(nome);

        Sabor sabor = mapper.toEntity(request);
        sabor.setNome(nome);
        sabor.setAtivo(true);
        sabor = salvar(sabor);

        return mapper.toResponse(sabor);
    }

    public SaborResponse atualizar(Integer id, SaborRequest request) {

        Sabor sabor = validator.validarSabor(id);

        validator.validarAtivo(sabor);
        String nome = request.getNome().trim();
        validator.validarNomeAtualizacao(id, nome);

        mapper.updateEntity(sabor, request);
        sabor.setNome(nome);
        sabor = salvar(sabor);

        return mapper.toResponse(sabor);
    }

    @Transactional(readOnly = true)
    public SaborResponse buscarPorId(Integer id) {

        return mapper.toResponse(validator.validarSabor(id));
    }

    @Transactional(readOnly = true)
    public Page<SaborResumoResponse> listar(SaborFiltro filtro, Pageable pageable
    ) {
        Specification<Sabor> specification = montarSpecification(filtro);
        Pageable ordenado = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "nome"));

        return repository.findAll(specification, ordenado).map(mapper::toResumoResponse);
    }

    private Specification<Sabor> montarSpecification(SaborFiltro filtro) {
        if (filtro == null) {
            return Specification.where(SaborSpecification.somenteAtivos());
        }

        Specification<Sabor> spec = Specification.where(
                filtro.getAtivo() == null
                        ? SaborSpecification.somenteAtivos()
                        : SaborSpecification.ativo(filtro.getAtivo())
        );

        if (filtro.getNome() != null && !filtro.getNome().isBlank()) {
            spec = spec.and(SaborSpecification.nome(filtro.getNome()));
        }

        return spec;
    }

    public void desativar(Integer id) {

        Sabor sabor = validator.validarSabor(id);

        validator.validarAtivo(sabor);
        sabor.setAtivo(false);
        repository.save(sabor);
    }

    private Sabor salvar(Sabor sabor) {
        try {
            return repository.saveAndFlush(sabor);
        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException(ErrorEnum.SABOR_JA_CADASTRADO);
        }
    }
}
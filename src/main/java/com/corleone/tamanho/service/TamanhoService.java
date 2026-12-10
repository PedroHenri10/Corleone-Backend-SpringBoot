package com.corleone.tamanho.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.tamanho.dto.TamanhoFiltro;
import com.corleone.tamanho.dto.TamanhoRequest;
import com.corleone.tamanho.dto.TamanhoResponse;
import com.corleone.tamanho.dto.TamanhoResumoResponse;
import com.corleone.tamanho.entity.Tamanho;
import com.corleone.tamanho.mapper.TamanhoMapper;
import com.corleone.tamanho.repository.TamanhoRepository;
import com.corleone.tamanho.specification.TamanhoSpecification;
import com.corleone.tamanho.validator.TamanhoValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
@Transactional
public class TamanhoService {

    private final TamanhoRepository repository;
    private final TamanhoMapper mapper;
    private final TamanhoValidator validator;

    public TamanhoResponse criar(TamanhoRequest request) {

        String nome = request.getNome().trim();
        validator.validarNomeCadastro(nome);

        Tamanho tamanho = mapper.toEntity(request);
        tamanho.setNome(nome);
        tamanho.setAtivo(true);
        tamanho = salvar(tamanho);

        return mapper.toResponse(tamanho);
    }

    public TamanhoResponse atualizar(Integer id, TamanhoRequest request) {

        Tamanho tamanho = validator.validarTamanho(id);

        validator.validarAtivo(tamanho);
        String nome = request.getNome().trim();
        validator.validarNomeAtualizacao(id, nome);

        mapper.updateEntity(tamanho, request);
        tamanho.setNome(nome);
        tamanho = salvar(tamanho);

        return mapper.toResponse(tamanho);
    }

    @Transactional(readOnly = true)
    public TamanhoResponse buscarPorId(Integer id) {

        return mapper.toResponse(validator.validarTamanho(id));
    }

    @Transactional(readOnly = true)
    public Page<TamanhoResumoResponse> listar(TamanhoFiltro filtro, Pageable pageable) {
        Pageable ordenado = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.ASC, "nome"));
        return repository.findAll(TamanhoSpecification.filtrar(filtro), ordenado)
                .map(mapper::toResumoResponse);
    }

    public void desativar(Integer id) {

        Tamanho tamanho = validator.validarTamanho(id);

        validator.validarAtivo(tamanho);
        tamanho.setAtivo(false);
        repository.save(tamanho);
    }

    private Tamanho salvar(Tamanho tamanho) {
        try {
            return repository.saveAndFlush(tamanho);
        } catch (DataIntegrityViolationException exception) {
            throw new BusinessException(ErrorEnum.TAMANHO_JA_CADASTRADO);
        }
    }
}

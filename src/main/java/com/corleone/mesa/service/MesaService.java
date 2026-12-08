package com.corleone.mesa.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.dto.MesaFilter;
import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.mapper.MesaMapper;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.mesa.specification.MesaSpecification;
import com.corleone.mesa.validator.MesaValidator;
import com.corleone.shared.enums.StatusMesa;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class MesaService {

    private final MesaRepository repository;
    private final MesaMapper mapper;
    private final MesaValidator validator;

    public MesaResponse criar(MesaRequest request) {

        validator.validarNumeroDuplicado(request.getNumero());

        Mesa mesa = mapper.toEntity(request);
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        mesa.setStatus(StatusMesa.LIVRE);
        mesa.setAtivo(true);
        mesa.setDataCriacao(agora);
        mesa.setDataAtualizacao(agora);

        return mapper.toResponse(salvar(mesa));
    }

    public MesaResponse atualizar(Integer id, MesaRequest request) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeAtualizar(mesa);

        validator.validarNumeroDuplicado(request.getNumero(), id);

        mapper.updateEntity(mesa, request);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        return mapper.toResponse(salvar(mesa));
    }

    @Transactional(readOnly = true)
    public MesaResponse buscarPorId(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        return mapper.toResponse(mesa);
    }

    @Transactional(readOnly = true)
    public Page<MesaResumoResponse> listar(MesaFilter filter, Pageable pageable) {
        Pageable paginacao = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("numero").ascending()
        );

        return repository.findAll(MesaSpecification.filtro(filter), paginacao)
                .map(mapper::toResumoResponse);
    }

    public void desativar(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeDesativar(mesa);

        mesa.setAtivo(false);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        repository.save(mesa);
    }

    public MesaResponse abrirMesa(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeAbrir(mesa);

        mesa.setStatus(StatusMesa.OCUPADA);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        mesa = repository.save(mesa);

        return mapper.toResponse(mesa);
    }

    public MesaResponse fecharMesa(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeFechar(mesa);

        mesa.setStatus(StatusMesa.LIVRE);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        mesa = repository.save(mesa);

        return mapper.toResponse(mesa);
    }

    public MesaResponse reservarMesa(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeReservar(mesa);

        mesa.setStatus(StatusMesa.RESERVADA);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        mesa = repository.save(mesa);

        return mapper.toResponse(mesa);
    }

    public MesaResponse cancelarReserva(Integer id) {

        Mesa mesa = validator.validarMesa(id);

        validator.validarPodeCancelarReserva(mesa);

        mesa.setStatus(StatusMesa.LIVRE);
        mesa.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        mesa = repository.save(mesa);

        return mapper.toResponse(mesa);
    }

    private Mesa salvar(Mesa mesa) {
        try {
            return repository.saveAndFlush(mesa);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(ErrorEnum.MESA_JA_CADASTRADA);
        }
    }

}
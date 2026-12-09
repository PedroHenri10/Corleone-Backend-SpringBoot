package com.corleone.pagamento.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.pagamento.dto.PagamentoFilter;
import com.corleone.pagamento.dto.PagamentoRequest;
import com.corleone.pagamento.dto.PagamentoResponse;
import com.corleone.pagamento.dto.PagamentoResumoResponse;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.mapper.PagamentoMapper;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pagamento.specification.PagamentoSpecification;
import com.corleone.pagamento.validator.PagamentoValidator;
import com.corleone.shared.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class PagamentoService {

    private final PagamentoRepository repository;
    private final PagamentoMapper mapper;
    private final PagamentoValidator validator;

    public PagamentoResponse criar(PagamentoRequest request) {
        request.setNome(request.getNome().trim());
        validator.validarNomeDuplicado(request.getNome());

        Pagamento pagamento = mapper.toEntity(request);
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        pagamento.setAtivo(true);
        pagamento.setDataCriacao(agora);
        pagamento.setDataAtualizacao(agora);

        return mapper.toResponse(salvar(pagamento));
    }

    public PagamentoResponse atualizar(Integer id, PagamentoRequest request) {
        request.setNome(request.getNome().trim());

        Pagamento pagamento = validator.validarPagamento(id);
        validator.validarPodeAtualizar(pagamento);
        validator.validarNomeDuplicado(request.getNome(), id);

        mapper.updateEntity(pagamento, request);
        pagamento.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        return mapper.toResponse(salvar(pagamento));
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorId(Integer id) {
        return mapper.toResponse(validator.validarPagamento(id));
    }

    @Transactional(readOnly = true)
    public Page<PagamentoResumoResponse> listar(PagamentoFilter filtro, Pageable pageable) {
        Pageable paginacao = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("nome").ascending()
        );

        return repository.findAll(PagamentoSpecification.filtro(filtro), paginacao)
                .map(mapper::toResumoResponse);
    }

    public PagamentoResponse ativar(Integer id) {
        Pagamento pagamento = validator.validarPagamento(id);
        validator.validarPodeAtivar(pagamento);

        pagamento.setAtivo(true);
        pagamento.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        return mapper.toResponse(repository.save(pagamento));
    }

    public PagamentoResponse desativar(Integer id) {
        Pagamento pagamento = validator.validarPagamento(id);
        validator.validarPodeDesativar(pagamento);

        pagamento.setAtivo(false);
        pagamento.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        return mapper.toResponse(repository.save(pagamento));
    }

    private Pagamento salvar(Pagamento pagamento) {
        try {
            return repository.saveAndFlush(pagamento);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(ErrorEnum.PAGAMENTO_JA_CADASTRADO);
        }
    }
}

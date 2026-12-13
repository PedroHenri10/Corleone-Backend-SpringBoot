package com.corleone.produto.service;

import com.corleone.categoria.entity.Categoria;
import com.corleone.categoria.repository.CategoriaRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.fornecedor.entity.Fornecedor;
import com.corleone.fornecedor.repository.FornecedorRepository;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.ingrediente.repository.IngredienteRepository;
import com.corleone.produto.dto.*;
import com.corleone.produto.entity.*;
import com.corleone.produto.mapper.ProdutoMapper;
import com.corleone.produto.repository.*;
import com.corleone.produto.specification.ProdutoSpecification;
import com.corleone.produto.validator.ProdutoValidator;
import com.corleone.sabor.entity.Sabor;
import com.corleone.sabor.repository.SaborRepository;
import com.corleone.shared.util.DateUtils;
import com.corleone.tamanho.entity.Tamanho;
import com.corleone.tamanho.repository.TamanhoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProdutoService {

    private static final int MYSQL_CHAVE_DUPLICADA = 1062;
    // V4__produto.sql: UNIQUE sem nome explítico gera a chave pro_cod no MySQL.
    private static final Pattern CHAVE_CODIGO = Pattern.compile(" for key '(?:produto\\.)?pro_cod'\\z");

    private final ProdutoRepository repository;

    private final ProdutoMapper mapper;

    private final ProdutoValidator validator;

    private final CategoriaRepository categoriaRepository;

    private final FornecedorRepository fornecedorRepository;

    private final IngredienteRepository ingredienteRepository;

    private final SaborRepository saborRepository;

    private final TamanhoRepository tamanhoRepository;

    private final ProdutoIngredienteRepository produtoIngredienteRepository;

    public ProdutoResponse criar(ProdutoRequest request) {
        validator.validarVinculos(request);
        validator.validarCodigoCadastro(request.getCodigo());

        Fornecedor fornecedor = fornecedorRepository.findById(request.getFornecedorId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.FORNECEDOR_NAO_ENCONTRADO));

        validator.validarFornecedorAtivo(fornecedor);

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.CATEGORIA_NAO_ENCONTRADA));

        validator.validarCategoriaAtiva(categoria);

        Produto produto = mapper.toEntity(request, fornecedor, categoria);
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        produto.setAtivo(true);
        produto.setDataCriacao(agora);
        produto.setSabores(montarSabores(produto, request));
        produto.setTamanhos(montarTamanhos(produto, request));
        produto.setIngredientes(new ArrayList<>());
        List<ProdutoIngrediente> ingredientes = request.getIngredientes() == null
                ? List.of()
                : montarIngredientes(produto, request, agora);

        try {
            produto = repository.saveAndFlush(produto);
            incluirIngredientes(produto, ingredientes);
        } catch (DataIntegrityViolationException falha) {
            throw traduzirConflitoCodigo(falha);
        }

        return mapper.toResponse(produto);
    }

    public ProdutoResponse atualizar(Integer id, ProdutoRequest request) {
        Produto produto = validator.validarProduto(id);

        validator.validarVinculos(request);
        validator.validarCodigoAtualizacao(id, request.getCodigo());

        Fornecedor fornecedor = fornecedorRepository.findById(request.getFornecedorId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.FORNECEDOR_NAO_ENCONTRADO));

        validator.validarFornecedorAtivo(fornecedor);

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.CATEGORIA_NAO_ENCONTRADA));

        validator.validarCategoriaAtiva(categoria);

        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);
        List<ProdutoSabor> sabores = montarSabores(produto, request);
        List<ProdutoTamanho> tamanhos = montarTamanhos(produto, request);
        List<ProdutoIngrediente> ingredientes = request.getIngredientes() == null
                ? null
                : montarIngredientes(produto, request, agora);

        mapper.updateEntity(produto, request, fornecedor, categoria);
        produto.setDataAtualizacao(agora);

        try {
            atualizarRelacionamentos(produto, sabores, tamanhos, ingredientes);
            repository.flush();
        } catch (DataIntegrityViolationException falha) {
            throw traduzirConflitoCodigo(falha);
        }

        return mapper.toResponse(produto);
    }

    @Transactional(readOnly = true)
    public ProdutoResponse buscarPorId(Integer id) {
        Produto produto = validator.validarProduto(id);

        return mapper.toResponse(produto);
    }

    @Transactional(readOnly = true)
    public Page<ProdutoResumoResponse> listar(ProdutoFilter filtro, Pageable pageable) {
        Specification<Produto> specification = ProdutoSpecification.filtrar(filtro);

        return repository.findAll(specification, pageable).map(mapper::toResumoResponse);
    }

    public void desativar(Integer id) {

        Produto produto = validator.validarProduto(id);

        if (Boolean.FALSE.equals(produto.getAtivo())) {
            throw new BusinessException(ErrorEnum.PRODUTO_INATIVO);
        }

        produto.setAtivo(false);
        produto.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));

        repository.save(produto);
    }

    private List<ProdutoSabor> montarSabores(Produto produto, ProdutoRequest request) {
        return request.getSabores()
                .stream()
                .map(item -> {

                    Sabor sabor = saborRepository.findById(item.getSaborId())
                            .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.SABOR_NAO_ENCONTRADO));

                    validator.validarSaborAtivo(sabor);

                    return ProdutoSabor.builder()
                            .produto(produto)
                            .sabor(sabor)
                            .build();

                })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private List<ProdutoIngrediente> montarIngredientes(Produto produto, ProdutoRequest request, LocalDateTime agora) {
        return request.getIngredientes()
                .stream()
                .map(item -> {

                    Ingrediente ingrediente = ingredienteRepository.findById(item.getIngredienteId())
                            .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.INGREDIENTE_NAO_ENCONTRADO));

                    validator.validarIngredienteAtivo(ingrediente);

                    return ProdutoIngrediente.builder()
                            .produto(produto)
                            .ingrediente(ingrediente)
                            .quantidade(item.getQuantidade())
                            .unidade(item.getUnidade())
                            .dataCriacao(agora)
                            .build();

                })
                .toList();
    }

    private List<ProdutoTamanho> montarTamanhos(Produto produto, ProdutoRequest request) {
        return request.getTamanhos()
                .stream()
                .map(item -> {

                    Tamanho tamanho = tamanhoRepository.findById(item.getTamanhoId())
                            .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.TAMANHO_NAO_ENCONTRADO));

                    validator.validarTamanhoAtivo(tamanho);

                    return ProdutoTamanho.builder()
                            .produto(produto)
                            .tamanho(tamanho)
                            .preco(item.getPreco())
                            .build();

                })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void atualizarRelacionamentos(Produto produto, List<ProdutoSabor> sabores,
                                           List<ProdutoTamanho> tamanhos, List<ProdutoIngrediente> ingredientes) {
        Alteracoes<ProdutoSabor> alteracoesSabores = reconciliarVinculos(produto.getSabores(), sabores,
                vinculo -> vinculo.getSabor().getId(), (atual, solicitado) -> {});
        produto.getSabores().addAll(alteracoesSabores.novos());

        Alteracoes<ProdutoTamanho> alteracoesTamanhos = reconciliarVinculos(produto.getTamanhos(), tamanhos,
                vinculo -> vinculo.getTamanho().getId(), (atual, solicitado) -> atual.setPreco(solicitado.getPreco()));
        produto.getTamanhos().addAll(alteracoesTamanhos.novos());

        if (ingredientes != null) {
            Alteracoes<ProdutoIngrediente> alteracoes = reconciliarVinculos(produto.getIngredientes(), ingredientes,
                    vinculo -> vinculo.getIngrediente().getId(), (atual, solicitado) -> {
                        atual.setQuantidade(solicitado.getQuantidade());
                        atual.setUnidade(solicitado.getUnidade());
                    });
            if (!alteracoes.removidos().isEmpty()) {
                produtoIngredienteRepository.deleteAll(alteracoes.removidos());
            }
            incluirIngredientes(produto, alteracoes.novos());
        }
    }

    private void incluirIngredientes(Produto produto, List<ProdutoIngrediente> novos) {
        if (!novos.isEmpty()) {
            produto.getIngredientes().addAll(produtoIngredienteRepository.saveAll(novos));
        }
    }

    private <V> Alteracoes<V> reconciliarVinculos(List<V> atuais, List<V> solicitados,
                                                 Function<V, Integer> obterId, BiConsumer<V, V> atualizar) {
        Map<Integer, V> atuaisPorId = new HashMap<>();
        atuais.forEach(vinculo -> atuaisPorId.putIfAbsent(obterId.apply(vinculo), vinculo));

        Set<V> mantidos = Collections.newSetFromMap(new IdentityHashMap<>());
        List<V> novos = new ArrayList<>();
        for (V solicitado : solicitados) {
            V atual = atuaisPorId.get(obterId.apply(solicitado));
            if (atual == null) {
                novos.add(solicitado);
            } else {
                atualizar.accept(atual, solicitado);
                mantidos.add(atual);
            }
        }

        List<V> removidos = new ArrayList<>();
        atuais.removeIf(atual -> {
            if (mantidos.contains(atual)) {
                return false;
            }
            removidos.add(atual);
            return true;
        });
        return new Alteracoes<>(removidos, novos);
    }

    private record Alteracoes<V>(List<V> removidos, List<V> novos) {}

    private RuntimeException traduzirConflitoCodigo(DataIntegrityViolationException falha) {
        for (Throwable causa = falha.getCause(); causa != null; causa = causa.getCause()) {
            if (causa instanceof SQLException sql) {
                for (SQLException erro = sql; erro != null; erro = erro.getNextException()) {
                    if (erro.getErrorCode() == MYSQL_CHAVE_DUPLICADA
                            && erro.getMessage() != null && CHAVE_CODIGO.matcher(erro.getMessage()).find()) {
                        BusinessException conflito = new BusinessException(ErrorEnum.PRODUTO_JA_CADASTRADO);
                        conflito.initCause(falha);
                        return conflito;
                    }
                }
            }
        }
        return falha;
    }
}
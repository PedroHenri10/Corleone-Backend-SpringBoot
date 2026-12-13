package com.corleone.produto.service;

import com.corleone.categoria.entity.Categoria;
import com.corleone.categoria.repository.CategoriaRepository;
import com.corleone.fornecedor.entity.Fornecedor;
import com.corleone.fornecedor.repository.FornecedorRepository;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.ingrediente.repository.IngredienteRepository;
import com.corleone.produto.dto.ProdutoIngredienteRequest;
import com.corleone.produto.dto.ProdutoRequest;
import com.corleone.produto.entity.Produto;
import com.corleone.produto.entity.ProdutoIngrediente;
import com.corleone.produto.mapper.ProdutoMapper;
import com.corleone.produto.repository.ProdutoIngredienteRepository;
import com.corleone.produto.repository.ProdutoRepository;
import com.corleone.produto.validator.ProdutoValidator;
import com.corleone.sabor.repository.SaborRepository;
import com.corleone.tamanho.repository.TamanhoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock ProdutoRepository repository;
    @Mock ProdutoMapper mapper;
    @Mock ProdutoValidator validator;
    @Mock CategoriaRepository categoriaRepository;
    @Mock FornecedorRepository fornecedorRepository;
    @Mock SaborRepository saborRepository;
    @Mock IngredienteRepository ingredienteRepository;
    @Mock TamanhoRepository tamanhoRepository;
    @Mock ProdutoIngredienteRepository produtoIngredienteRepository;
    @InjectMocks ProdutoService service;

    private Produto produto;
    private ProdutoRequest request;
    private ProdutoIngrediente existente;

    @BeforeEach
    void prepararAtualizacao() {
        existente = ProdutoIngrediente.builder()
                .id(20)
                .ingrediente(Ingrediente.builder().id(10).build())
                .quantidade(BigDecimal.ONE)
                .dataCriacao(LocalDateTime.of(2026, 1, 1, 0, 0))
                .build();
        produto = Produto.builder().id(1)
                .ingredientes(new ArrayList<>(List.of(existente)))
                .sabores(new ArrayList<>())
                .tamanhos(new ArrayList<>())
                .build();
        existente.setProduto(produto);
        request = new ProdutoRequest();
        request.setCategoriaId(1);
        request.setFornecedorId(2);
        request.setSabores(List.of());
        request.setTamanhos(List.of());
        when(validator.validarProduto(1)).thenReturn(produto);
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(new Categoria()));
        when(fornecedorRepository.findById(2)).thenReturn(Optional.of(new Fornecedor()));
    }

    @Test
    void ingredienteOmitidoPreservaFichaTecnica() {
        service.atualizar(1, request);

        assertSame(existente, produto.getIngredientes().getFirst());
        verifyNoInteractions(produtoIngredienteRepository);
    }

    @Test
    void listaVaziaRemoveVinculosExplicitamente() {
        request.setIngredientes(List.of());
        service.atualizar(1, request);

        assertTrue(produto.getIngredientes().isEmpty());
        verify(produtoIngredienteRepository).deleteAll(List.of(existente));
    }

    @Test
    void persisteNovoIngredienteEPreservaIdentidadeDoVinculoExistente() {
        var novo = Ingrediente.builder().id(11).build();
        when(ingredienteRepository.findById(10)).thenReturn(Optional.of(existente.getIngrediente()));
        when(ingredienteRepository.findById(11)).thenReturn(Optional.of(novo));
        when(produtoIngredienteRepository.saveAll(anyList())).thenAnswer(invocacao -> invocacao.getArgument(0));
        request.setIngredientes(List.of(ingrediente(10), ingrediente(11)));

        service.atualizar(1, request);

        assertEquals(2, produto.getIngredientes().size());
        assertSame(existente, produto.getIngredientes().getFirst());
        assertEquals(20, existente.getId());
        assertEquals(BigDecimal.valueOf(2), existente.getQuantidade());
        assertSame(novo, produto.getIngredientes().getLast().getIngrediente());
        assertSame(produto, produto.getIngredientes().getLast().getProduto());
        verify(produtoIngredienteRepository).saveAll(List.of(produto.getIngredientes().getLast()));
    }

    private ProdutoIngredienteRequest ingrediente(int id) {
        var request = new ProdutoIngredienteRequest();
        request.setIngredienteId(id);
        request.setQuantidade(BigDecimal.valueOf(2));
        return request;
    }
}

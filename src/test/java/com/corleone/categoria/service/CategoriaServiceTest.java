package com.corleone.categoria.service;

import com.corleone.categoria.dto.CategoriaRequest;
import com.corleone.categoria.dto.CategoriaResponse;
import com.corleone.categoria.dto.CategoriaResumoResponse;
import com.corleone.categoria.entity.Categoria;
import com.corleone.categoria.mapper.CategoriaMapper;
import com.corleone.categoria.repository.CategoriaRepository;
import com.corleone.categoria.validator.CategoriaValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock CategoriaRepository repository;
    @Mock CategoriaMapper mapper;
    @Mock CategoriaValidator validator;
    @InjectMocks CategoriaService service;

    @Test
    void criarCortaNomeAtivaERegistraDatas() {
        CategoriaRequest request = request("  Pizzas  ");
        Categoria categoria = Categoria.builder().catNome("Pizzas").build();
        CategoriaResponse resposta = CategoriaResponse.builder().id(4).nome("Pizzas").ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(categoria);
        when(repository.save(categoria)).thenAnswer(invocacao -> {
            Categoria salva = invocacao.getArgument(0);
            salva.setId(4);
            return salva;
        });
        when(mapper.toResponse(categoria)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.criar(request));

        assertEquals("Pizzas", request.getNome());
        assertEquals(true, categoria.getCatAtivo());
        assertFalse(categoria.getCatDtCriacao().isBefore(antes.minusSeconds(5)));
        assertFalse(categoria.getCatDtAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarNomeCadastro("Pizzas");
    }

    @Test
    void criarNaoSalvaNomeDuplicado() {
        doThrow(new BusinessException(ErrorEnum.CATEGORIA_JA_CADASTRADA))
                .when(validator).validarNomeCadastro("Pizzas");

        assertEquals(ErrorEnum.CATEGORIA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.criar(request("Pizzas"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void atualizarCortaNomeAtualizaDescricaoEData() {
        CategoriaRequest request = request("  Doces  ");
        Categoria categoria = Categoria.builder().id(4).catNome("Pizzas").catAtivo(true).build();
        CategoriaResponse resposta = CategoriaResponse.builder().id(4).nome("Doces").ativo(true).build();
        when(validator.validarCategoria(4)).thenReturn(categoria);
        when(repository.save(categoria)).thenReturn(categoria);
        when(mapper.toResponse(categoria)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("Doces", request.getNome());
        assertFalse(categoria.getCatDtAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarNomeAtualizacao(4, "Doces");
        verify(mapper).updateEntity(categoria, request);
    }

    @Test
    void atualizarNaoSalvaNomeDeOutraCategoria() {
        when(validator.validarCategoria(4)).thenReturn(Categoria.builder().id(4).catAtivo(true).build());
        doThrow(new BusinessException(ErrorEnum.CATEGORIA_JA_CADASTRADA))
                .when(validator).validarNomeAtualizacao(4, "Pizzas");

        assertEquals(ErrorEnum.CATEGORIA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.atualizar(4, request("Pizzas"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveCategoriaExistente() {
        Categoria categoria = Categoria.builder().id(4).build();
        CategoriaResponse resposta = CategoriaResponse.builder().id(4).build();
        when(validator.validarCategoria(4)).thenReturn(categoria);
        when(mapper.toResponse(categoria)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(4));
    }

    @Test
    void listarConsultaAtivasOrdenadasPeloRepositorio() {
        when(repository.findAllByCatAtivoTrueOrderByCatNomeAsc())
                .thenReturn(List.of(Categoria.builder().id(4).catNome("Doces").build()));
        when(mapper.toResumoResponse(any(Categoria.class)))
                .thenReturn(CategoriaResumoResponse.builder().id(4).nome("Doces").build());

        assertEquals("Doces", service.listar().getFirst().getNome());
        verify(repository).findAllByCatAtivoTrueOrderByCatNomeAsc();
    }

    @Test
    void desativarMarcaCategoriaComoInativaESalva() {
        Categoria categoria = Categoria.builder().id(4).catAtivo(true).build();
        when(validator.validarCategoria(4)).thenReturn(categoria);

        service.desativar(4);

        assertEquals(false, categoria.getCatAtivo());
        assertFalse(categoria.getCatDtAtualizacao().isBefore(LocalDateTime.now(DateUtils.BR_ZONE).minusSeconds(5)));
        verify(repository).save(categoria);
    }

    @Test
    void desativarRecusaCategoriaJaInativa() {
        when(validator.validarCategoria(4)).thenReturn(Categoria.builder().id(4).catAtivo(false).build());

        assertEquals(ErrorEnum.CATEGORIA_INATIVO, assertThrows(BusinessException.class,
                () -> service.desativar(4)).getErrorEnum());
        verify(repository, never()).save(any());
    }

    private static CategoriaRequest request(String nome) {
        return CategoriaRequest.builder().nome(nome).descricao("Descrição da categoria").build();
    }
}

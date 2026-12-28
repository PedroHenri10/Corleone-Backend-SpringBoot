package com.corleone.ingrediente.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.ingrediente.dto.IngredienteFilter;
import com.corleone.ingrediente.dto.IngredienteRequest;
import com.corleone.ingrediente.dto.IngredienteResponse;
import com.corleone.ingrediente.dto.IngredienteResumoResponse;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.ingrediente.mapper.IngredienteMapper;
import com.corleone.ingrediente.repository.IngredienteRepository;
import com.corleone.ingrediente.validator.IngredienteValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredienteServiceTest {

    @Mock IngredienteRepository repository;
    @Mock IngredienteMapper mapper;
    @Mock IngredienteValidator validator;
    @InjectMocks IngredienteService service;

    @Test
    void criarValidaNomeAtivaEGrava() {
        IngredienteRequest request = pedido("Mussarela");
        Ingrediente entidade = Ingrediente.builder().nome("Mussarela").build();
        IngredienteResponse resposta = IngredienteResponse.builder().id(3).nome("Mussarela").ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            Ingrediente salva = invocacao.getArgument(0);
            salva.setId(3);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertTrue(entidade.getAtivo());
        assertEquals(3, entidade.getId());
        verify(validator).validarNomeCadastro("Mussarela");
        verify(repository).save(entidade);
    }

    @Test
    void criarNaoGravaNomeDuplicado() {
        doThrow(new BusinessException(ErrorEnum.INGREDIENTE_JA_CADASTRADO))
                .when(validator).validarNomeCadastro("Mussarela");

        assertEquals(ErrorEnum.INGREDIENTE_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.criar(pedido("Mussarela"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void atualizarRegravaCamposSemAlterarAtivoPeloServico() {
        IngredienteRequest request = pedido("Calabresa");
        Ingrediente existente = Ingrediente.builder().id(3).nome("Mussarela").ativo(true).build();
        IngredienteResponse resposta = IngredienteResponse.builder().id(3).nome("Calabresa").ativo(true).build();
        when(validator.validarIngrediente(3)).thenReturn(existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(3, request));

        verify(validator).validarNomeAtualizacao(3, "Calabresa");
        verify(mapper).updateEntity(existente, request);
        verify(validator, never()).validarNomeCadastro(any());
    }

    @Test
    void atualizarNaoSalvaQuandoONomePertenceAOutroIngrediente() {
        when(validator.validarIngrediente(3)).thenReturn(Ingrediente.builder().id(3).ativo(true).build());
        doThrow(new BusinessException(ErrorEnum.INGREDIENTE_JA_CADASTRADO))
                .when(validator).validarNomeAtualizacao(3, "Mussarela");

        assertEquals(ErrorEnum.INGREDIENTE_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.atualizar(3, pedido("Mussarela"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveOIngredienteExistente() {
        Ingrediente existente = Ingrediente.builder().id(3).build();
        IngredienteResponse resposta = IngredienteResponse.builder().id(3).build();
        when(validator.validarIngrediente(3)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(3));
    }

    @Test
    void listarEncaminhaFiltroEPagina() {
        IngredienteFilter filtro = IngredienteFilter.builder().nome("Mussarela").unidade("KG").ativo(true).build();
        PageRequest pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), eq(pagina)))
                .thenReturn(new PageImpl<>(List.of(Ingrediente.builder().id(3).nome("Mussarela").build())));
        when(mapper.toResumoResponse(any()))
                .thenReturn(IngredienteResumoResponse.builder().id(3).nome("Mussarela").build());

        Page<IngredienteResumoResponse> resultado = service.listar(filtro, pagina);

        assertEquals(3, resultado.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void desativarMarcaComoInativo() {
        Ingrediente existente = Ingrediente.builder().id(3).ativo(true).build();
        when(validator.validarIngrediente(3)).thenReturn(existente);

        service.desativar(3);

        assertEquals(false, existente.getAtivo());
        verify(repository).save(existente);
        verify(repository, never()).delete(any(Ingrediente.class));
    }

    @Test
    void desativarRecusaIngredienteQueJaEstaInativo() {
        when(validator.validarIngrediente(3)).thenReturn(Ingrediente.builder().id(3).ativo(false).build());

        assertEquals(ErrorEnum.INGREDIENTE_INATIVO, assertThrows(BusinessException.class,
                () -> service.desativar(3)).getErrorEnum());

        verify(repository, never()).save(any());
    }

    private static IngredienteRequest pedido(String nome) {
        return IngredienteRequest.builder()
                .nome(nome)
                .unidade("KG")
                .custoUnitario(new BigDecimal("28.50"))
                .build();
    }
}

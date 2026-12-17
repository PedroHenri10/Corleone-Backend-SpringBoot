package com.corleone.borda.service;

import com.corleone.borda.dto.BordaRequest;
import com.corleone.borda.dto.BordaResponse;
import com.corleone.borda.dto.BordaResumoResponse;
import com.corleone.borda.entity.Borda;
import com.corleone.borda.mapper.BordaMapper;
import com.corleone.borda.repository.BordaRepository;
import com.corleone.borda.validator.BordaValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BordaServiceTest {

    @Mock BordaRepository repository;
    @Mock BordaMapper mapper;
    @Mock BordaValidator validator;
    @InjectMocks BordaService service;

    @Test
    void criarCortaONomeAtivaEGrava() {
        BordaRequest request = BordaRequest.builder().nome("  Catupiry  ").preco(new BigDecimal("8.50")).build();
        Borda entidade = Borda.builder().nome("Catupiry").preco(new BigDecimal("8.50")).build();
        BordaResponse resposta = BordaResponse.builder().id(4).nome("Catupiry").ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            Borda salva = invocacao.getArgument(0);
            salva.setId(4);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);

        assertSame(resposta, service.criar(request));

        assertEquals("Catupiry", request.getNome());
        assertTrue(entidade.getAtivo());
        assertEquals(4, entidade.getId());
        verify(validator).validarNomeCadastro("Catupiry");
    }

    @Test
    void criarNaoGravaNomeDuplicado() {
        doThrow(new BusinessException(ErrorEnum.BORDA_JA_CADASTRADA))
                .when(validator).validarNomeCadastro("Catupiry");

        assertEquals(ErrorEnum.BORDA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.criar(pedido("Catupiry"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void atualizarRegravaNomeEPrecoSemMexerNoAtivoPeloServico() {
        BordaRequest request = BordaRequest.builder().nome("  Cheddar  ").preco(new BigDecimal("6.00")).build();
        Borda existente = Borda.builder().id(4).nome("Catupiry").ativo(true).build();
        BordaResponse resposta = BordaResponse.builder().id(4).nome("Cheddar").ativo(true).build();
        when(validator.validarBorda(4)).thenReturn(existente);
        when(repository.save(existente)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("Cheddar", request.getNome());
        verify(validator).validarNomeAtualizacao(4, "Cheddar");
        verify(mapper).updateEntity(existente, request);
        verify(validator, never()).validarNomeCadastro(any());
    }

    @Test
    void atualizarNaoSalvaQuandoONomePertenceAOutraBorda() {
        when(validator.validarBorda(4)).thenReturn(Borda.builder().id(4).ativo(true).build());
        doThrow(new BusinessException(ErrorEnum.BORDA_JA_CADASTRADA))
                .when(validator).validarNomeAtualizacao(4, "Catupiry");

        assertEquals(ErrorEnum.BORDA_JA_CADASTRADA, assertThrows(BusinessException.class,
                () -> service.atualizar(4, pedido("Catupiry"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveABordaExistente() {
        Borda existente = Borda.builder().id(4).build();
        BordaResponse resposta = BordaResponse.builder().id(4).build();
        when(validator.validarBorda(4)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(4));
    }

    @Test
    void listarSoDevolveAsAtivas() {
        when(repository.findByAtivoTrue()).thenReturn(List.of(Borda.builder().id(4).nome("Catupiry").build()));
        when(mapper.toResumoResponse(any())).thenReturn(BordaResumoResponse.builder().id(4).nome("Catupiry").build());

        List<BordaResumoResponse> resultado = service.listar();

        assertEquals(1, resultado.size());
        assertEquals("Catupiry", resultado.getFirst().getNome());
        verify(repository).findByAtivoTrue();
    }

    @Test
    void desativarMarcaComoInativa() {
        Borda existente = Borda.builder().id(4).ativo(true).build();
        when(validator.validarBorda(4)).thenReturn(existente);

        service.desativar(4);

        assertEquals(false, existente.getAtivo());
        verify(repository).save(existente);
        verify(repository, never()).delete(any());
    }

    @Test
    void desativarRecusaBordaQueJaEstaInativa() {
        when(validator.validarBorda(4)).thenReturn(Borda.builder().id(4).ativo(false).build());

        assertEquals(ErrorEnum.BORDA_INATIVA, assertThrows(BusinessException.class,
                () -> service.desativar(4)).getErrorEnum());

        verify(repository, never()).save(any());
    }

    private static BordaRequest pedido(String nome) {
        return BordaRequest.builder().nome(nome).preco(new BigDecimal("8.50")).build();
    }
}

package com.corleone.estoque.service;

import com.corleone.estoque.dto.*;
import com.corleone.estoque.entity.*;
import com.corleone.estoque.event.EstoqueBaixoEvent;
import com.corleone.estoque.mapper.EstoqueMapper;
import com.corleone.estoque.repository.*;
import com.corleone.estoque.validator.*;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.produto.entity.Produto;
import com.corleone.shared.enums.TipoMovimentacao;
import com.corleone.shared.event.publisher.EventPublisher;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock EstoqueRepository estoqueRepository;
    @Mock EstoqueAtualRepository estoqueAtualRepository;
    @Mock EstoqueMapper mapper;
    @Mock EstoqueValidator validator;
    @Mock MovimentoIngredienteRepository movimentoRepository;
    @Mock MovimentoIngredienteValidator movimentoValidator;
    @Mock EstoqueIngredienteRepository estoqueIngredienteRepository;
    @Mock EventPublisher eventPublisher;
    @InjectMocks EstoqueService service;

    @Test
    void entradaDeProdutoGravaMovimentoAtualizaSaldoEDefineTipo() {
        EstoqueRequest request = produtoRequest("4.000");
        Produto produto = Produto.builder().id(1).ativo(true).estoqueMinimo(new BigDecimal("2")).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueAtual atual = EstoqueAtual.builder().quantidade(new BigDecimal("3.000")).build();
        Estoque movimento = new Estoque();
        EstoqueResponse resposta = EstoqueResponse.builder().id(8).build();
        when(validator.validarProdutoAtivo(1)).thenReturn(produto);
        when(validator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(mapper.toEntity(request)).thenReturn(movimento);
        when(estoqueRepository.save(movimento)).thenReturn(movimento);
        when(validator.buscarOuCriarEstoqueAtual(produto)).thenReturn(atual);
        when(mapper.toResponse(movimento)).thenReturn(resposta);

        assertSame(resposta, service.entrada(request));

        assertSame(produto, movimento.getProduto());
        assertSame(funcionario, movimento.getFuncionario());
        assertEquals(TipoMovimentacao.ENTRADA, movimento.getTipo());
        assertEquals(new BigDecimal("7.000"), atual.getQuantidade());
        verify(estoqueAtualRepository).save(atual);
        verify(eventPublisher, never()).publish(any());
    }

    @Test
    void saidaInsuficienteNaoGravaMovimentoNemAlteraSaldo() {
        EstoqueRequest request = produtoRequest("5.000");
        Produto produto = Produto.builder().id(1).ativo(true).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueAtual atual = EstoqueAtual.builder().quantidade(new BigDecimal("2.000")).build();
        when(validator.validarProdutoAtivo(1)).thenReturn(produto);
        when(validator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(validator.buscarOuCriarEstoqueAtual(produto)).thenReturn(atual);

        assertEquals(ErrorEnum.ESTOQUE_INSUFICIENTE,
                assertThrows(BusinessException.class, () -> service.saida(request)).getErrorEnum());

        verify(estoqueRepository, never()).save(any());
        verify(estoqueAtualRepository, never()).save(any());
    }

    @Test
    void saidaAbaixoDoMinimoPublicaEvento() {
        EstoqueRequest request = produtoRequest("4.000");
        Produto produto = Produto.builder().id(1).ativo(true).estoqueMinimo(new BigDecimal("2")).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueAtual atual = EstoqueAtual.builder().quantidade(new BigDecimal("5.000")).build();
        Estoque movimento = new Estoque();
        when(validator.validarProdutoAtivo(1)).thenReturn(produto);
        when(validator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(validator.buscarOuCriarEstoqueAtual(produto)).thenReturn(atual);
        when(mapper.toEntity(request)).thenReturn(movimento);
        when(estoqueRepository.save(movimento)).thenReturn(movimento);
        when(mapper.toResponse(movimento)).thenReturn(EstoqueResponse.builder().build());

        service.saida(request);

        assertEquals(new BigDecimal("1.000"), atual.getQuantidade());
        verify(eventPublisher).publish(any(EstoqueBaixoEvent.class));
    }

    @Test
    void ajusteDefineSaldoExatoEPublicaEventoQuandoAbaixoDoMinimo() {
        EstoqueRequest request = produtoRequest("1.000");
        Produto produto = Produto.builder().id(1).ativo(true).estoqueMinimo(new BigDecimal("2")).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueAtual atual = EstoqueAtual.builder().quantidade(new BigDecimal("9.000")).build();
        Estoque movimento = new Estoque();
        when(validator.validarProdutoAtivo(1)).thenReturn(produto);
        when(validator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(validator.buscarOuCriarEstoqueAtual(produto)).thenReturn(atual);
        when(mapper.toEntity(request)).thenReturn(movimento);
        when(estoqueRepository.save(movimento)).thenReturn(movimento);
        when(mapper.toResponse(movimento)).thenReturn(EstoqueResponse.builder().build());

        service.ajuste(request);

        assertEquals(new BigDecimal("1.000"), atual.getQuantidade());
        assertEquals(TipoMovimentacao.AJUSTE, movimento.getTipo());
        verify(eventPublisher).publish(any(EstoqueBaixoEvent.class));
    }

    @Test
    void entradaDeIngredienteAtualizaSaldo() {
        MovimentoIngredienteRequest request = ingredienteRequest("2.000");
        Ingrediente ingrediente = Ingrediente.builder().id(3).ativo(true).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueIngrediente atual = EstoqueIngrediente.builder().quantidade(new BigDecimal("1.000")).build();
        MovimentoIngrediente movimento = new MovimentoIngrediente();
        when(movimentoValidator.validarIngredienteAtivo(3)).thenReturn(ingrediente);
        when(movimentoValidator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(mapper.toEntity(request)).thenReturn(movimento);
        when(movimentoRepository.save(movimento)).thenReturn(movimento);
        when(movimentoValidator.buscarOuCriarEstoque(ingrediente)).thenReturn(atual);
        when(mapper.toResponse(movimento)).thenReturn(MovimentoIngredienteResponse.builder().build());

        service.entradaIngrediente(request);

        assertEquals(new BigDecimal("3.000"), atual.getQuantidade());
        assertEquals(TipoMovimentacao.ENTRADA, movimento.getTipo());
        verify(estoqueIngredienteRepository).save(atual);
    }

    @Test
    void saidaDeIngredienteInsuficienteFalhaAntesDeSalvar() {
        MovimentoIngredienteRequest request = ingredienteRequest("4.000");
        Ingrediente ingrediente = Ingrediente.builder().id(3).ativo(true).build();
        Funcionario funcionario = Funcionario.builder().funId(2).funAtivo(true).build();
        EstoqueIngrediente atual = EstoqueIngrediente.builder().quantidade(new BigDecimal("1.000")).build();
        when(movimentoValidator.validarIngredienteAtivo(3)).thenReturn(ingrediente);
        when(movimentoValidator.validarFuncionarioAtivo(2)).thenReturn(funcionario);
        when(movimentoValidator.buscarOuCriarEstoque(ingrediente)).thenReturn(atual);

        assertEquals(ErrorEnum.ESTOQUE_INGREDIENTE_INSUFICIENTE,
                assertThrows(BusinessException.class, () -> service.saidaIngrediente(request)).getErrorEnum());
        verify(movimentoRepository, never()).save(any());
    }

    @Test
    void listarMovimentacoesAplicaMapperEListaEstoqueAtual() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(estoqueRepository.findAll(any(Specification.class), any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(Estoque.builder().id(8).build())));
        when(mapper.toResumoResponse(any(Estoque.class))).thenReturn(EstoqueResumoResponse.builder().id(8).build());

        Page<EstoqueResumoResponse> resultado = service.listar(new EstoqueFilter(), pageable);

        assertEquals(8, resultado.getContent().getFirst().getId());
        verify(estoqueRepository).findAll(any(Specification.class), any(org.springframework.data.domain.Pageable.class));
    }

    @Test
    void quantidadeInvalidaFalhaAntesDeConsultarProduto() {
        EstoqueRequest request = produtoRequest("0.000");

        assertEquals(ErrorEnum.ESTOQUE_QUANTIDADE_INVALIDA,
                assertThrows(BusinessException.class, () -> service.entrada(request)).getErrorEnum());
        verify(validator, never()).validarProdutoAtivo(any());
    }

    private static EstoqueRequest produtoRequest(String quantidade) {
        return EstoqueRequest.builder().produtoId(1).funcionarioId(2)
                .quantidade(new BigDecimal(quantidade)).valorUnitario(new BigDecimal("5.00")).build();
    }

    private static MovimentoIngredienteRequest ingredienteRequest(String quantidade) {
        return MovimentoIngredienteRequest.builder().ingredienteId(3).funcionarioId(2)
                .quantidade(new BigDecimal(quantidade)).valorUnitario(new BigDecimal("2.00")).build();
    }
}

package com.corleone.estoque.mapper;

import com.corleone.estoque.dto.*;
import com.corleone.estoque.entity.*;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.ingrediente.entity.Ingrediente;
import com.corleone.produto.entity.Produto;
import com.corleone.shared.enums.TipoMovimentacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EstoqueMapperTest {

    private final EstoqueMapper mapper = new EstoqueMapperImpl();

    @Test
    void requestDeProdutoMapeiaCamposEIgnoraRelacionamentos() {
        Estoque estoque = mapper.toEntity(EstoqueRequest.builder()
                .produtoId(1).funcionarioId(2).tipo(TipoMovimentacao.SAIDA)
                .quantidade(new BigDecimal("3.500")).valorUnitario(new BigDecimal("12.40"))
                .documento("NF-1").observacao("teste").build());

        assertNull(estoque.getId());
        assertEquals(new BigDecimal("3.500"), estoque.getQuantidade());
        assertEquals(new BigDecimal("12.40"), estoque.getValorUnitario());
        assertEquals("NF-1", estoque.getDocumento());
        assertNull(estoque.getProduto());
        assertNull(estoque.getFuncionario());
        assertNull(estoque.getTipo());
        assertNull(estoque.getDataMovimentacao());
    }

    @Test
    void respostaDeProdutoMapeiaRelacionamentos() {
        Estoque estoque = Estoque.builder().id(8)
                .produto(Produto.builder().id(1).nome("Pizza").build())
                .funcionario(Funcionario.builder().funId(2).funNome("Ana").build())
                .tipo(TipoMovimentacao.ENTRADA).quantidade(new BigDecimal("10.000"))
                .valorUnitario(new BigDecimal("5.50")).documento("NF-2").build();

        EstoqueResponse resposta = mapper.toResponse(estoque);

        assertEquals(8, resposta.getId());
        assertEquals(1, resposta.getProdutoId());
        assertEquals("Pizza", resposta.getProduto());
        assertEquals(2, resposta.getFuncionarioId());
        assertEquals("Ana", resposta.getFuncionario());
        assertEquals(TipoMovimentacao.ENTRADA, resposta.getTipo());
    }

    @Test
    void requestDeIngredienteMapeiaCamposEIgnoraRelacionamentos() {
        MovimentoIngrediente movimento = mapper.toEntity(MovimentoIngredienteRequest.builder()
                .ingredienteId(3).funcionarioId(2).tipo(TipoMovimentacao.ENTRADA)
                .quantidade(new BigDecimal("2.000")).valorUnitario(new BigDecimal("4.20"))
                .documento("NF-3").build());

        assertNull(movimento.getId());
        assertEquals(new BigDecimal("2.000"), movimento.getQuantidade());
        assertEquals(new BigDecimal("4.20"), movimento.getValorUnitario());
        assertNull(movimento.getIngrediente());
        assertNull(movimento.getFuncionario());
        assertNull(movimento.getTipo());
    }

    @Test
    void respostasDeResumoEEstoqueAtualMapeiamNome() {
        Produto produto = Produto.builder().id(1).nome("Pizza").build();
        Estoque estoque = Estoque.builder().id(8).produto(produto).tipo(TipoMovimentacao.SAIDA)
                .quantidade(new BigDecimal("1.000")).build();
        EstoqueAtual atual = EstoqueAtual.builder().produto(produto)
                .quantidade(new BigDecimal("9.000")).build();
        EstoqueIngrediente estoqueIngrediente = EstoqueIngrediente.builder()
                .ingrediente(Ingrediente.builder().id(3).nome("Queijo").build())
                .quantidade(new BigDecimal("4.000")).build();

        assertEquals("Pizza", mapper.toResumoResponse(estoque).getProduto());
        assertEquals(new BigDecimal("9.000"), mapper.toEstoqueAtualResponse(atual).getQuantidade());
        assertEquals("Queijo", mapper.toEstoqueIngredienteResponse(estoqueIngrediente).getIngrediente());
    }
}

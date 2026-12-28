package com.corleone.ingrediente.mapper;

import com.corleone.ingrediente.dto.IngredienteRequest;
import com.corleone.ingrediente.dto.IngredienteResponse;
import com.corleone.ingrediente.dto.IngredienteResumoResponse;
import com.corleone.ingrediente.entity.Ingrediente;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class IngredienteMapperTest {

    private final IngredienteMapper mapper = new IngredienteMapperImpl();

    @Test
    void entidadeNovaCopiaCamposDaRequestSemIdNemAtivo() {
        Ingrediente entidade = mapper.toEntity(IngredienteRequest.builder()
                .nome("Mussarela")
                .descricao("Queijo fatiado")
                .unidade("KG")
                .custoUnitario(new BigDecimal("28.50"))
                .estoqueMinimo(new BigDecimal("5.000"))
                .build());

        assertNull(entidade.getId());
        assertNull(entidade.getAtivo());
        assertEquals("Mussarela", entidade.getNome());
        assertEquals("Queijo fatiado", entidade.getDescricao());
        assertEquals("KG", entidade.getUnidade());
        assertEquals(new BigDecimal("28.50"), entidade.getCustoUnitario());
        assertEquals(new BigDecimal("5.000"), entidade.getEstoqueMinimo());
        assertNull(entidade.getDataCriacao());
        assertNull(entidade.getDataAtualizacao());
    }

    @Test
    void respostaCompletaMapeiaTodosOsCampos() {
        Ingrediente ingrediente = Ingrediente.builder()
                .id(3)
                .nome("Mussarela")
                .descricao("Queijo fatiado")
                .unidade("KG")
                .custoUnitario(new BigDecimal("28.50"))
                .estoqueMinimo(new BigDecimal("5.000"))
                .ativo(true)
                .build();

        IngredienteResponse resposta = mapper.toResponse(ingrediente);

        assertEquals(3, resposta.getId());
        assertEquals("Mussarela", resposta.getNome());
        assertEquals("Queijo fatiado", resposta.getDescricao());
        assertEquals("KG", resposta.getUnidade());
        assertEquals(new BigDecimal("28.50"), resposta.getCustoUnitario());
        assertEquals(new BigDecimal("5.000"), resposta.getEstoqueMinimo());
        assertEquals(true, resposta.getAtivo());
    }

    @Test
    void resumoNaoExpoeDescricaoCustoNemEstoqueMinimo() {
        IngredienteResumoResponse resumo = mapper.toResumoResponse(Ingrediente.builder()
                .id(3)
                .nome("Mussarela")
                .descricao("Queijo fatiado")
                .unidade("KG")
                .custoUnitario(new BigDecimal("28.50"))
                .estoqueMinimo(new BigDecimal("5.000"))
                .ativo(true)
                .build());

        assertEquals(3, resumo.getId());
        assertEquals("Mussarela", resumo.getNome());
        assertEquals("KG", resumo.getUnidade());
        assertEquals(true, resumo.getAtivo());
    }

    @Test
    void atualizacaoPreservaIdAtivoEDatas() {
        Ingrediente ingrediente = Ingrediente.builder()
                .id(3)
                .nome("Mussarela")
                .unidade("KG")
                .custoUnitario(new BigDecimal("28.50"))
                .ativo(false)
                .build();

        mapper.updateEntity(ingrediente, IngredienteRequest.builder()
                .nome("Calabresa")
                .unidade("UN")
                .custoUnitario(new BigDecimal("12.00"))
                .build());

        assertEquals(3, ingrediente.getId());
        assertEquals(false, ingrediente.getAtivo());
        assertEquals("Calabresa", ingrediente.getNome());
        assertEquals("UN", ingrediente.getUnidade());
        assertEquals(new BigDecimal("12.00"), ingrediente.getCustoUnitario());
    }
}

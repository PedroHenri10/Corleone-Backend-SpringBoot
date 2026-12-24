package com.corleone.fornecedor.mapper;

import com.corleone.endereco.entity.Endereco;
import com.corleone.fornecedor.dto.FornecedorRequest;
import com.corleone.fornecedor.dto.FornecedorResponse;
import com.corleone.fornecedor.dto.FornecedorResumoResponse;
import com.corleone.fornecedor.entity.Fornecedor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FornecedorMapperTest {

    private final FornecedorMapper mapper = new FornecedorMapperImpl();

    @Test
    void requestMapeiaCamposEEnderecoSemIdOuDatas() {
        Endereco endereco = Endereco.builder().id(2).endCidade("Campinas").endEstado("SP").build();
        Fornecedor fornecedor = mapper.toEntity(request(), endereco);

        assertNull(fornecedor.getId());
        assertEquals("Distribuidora Alfa", fornecedor.getForNome());
        assertEquals("Alfa", fornecedor.getForNomeFantasia());
        assertEquals("12345678000190", fornecedor.getForCnpj());
        assertEquals("contato@alfa.com", fornecedor.getForEmail());
        assertEquals(endereco, fornecedor.getEndereco());
        assertEquals(Boolean.TRUE, fornecedor.getForAtivo());
        assertNull(fornecedor.getForDtCriacao());
        assertNull(fornecedor.getForDtAtualizacao());
    }

    @Test
    void respostaMapeiaFornecedorEnderecoEStatus() {
        Fornecedor fornecedor = Fornecedor.builder().id(4).forNome("Distribuidora Alfa")
                .forNomeFantasia("Alfa").forCnpj("12345678000190").forTelefone("19999999999")
                .forEmail("contato@alfa.com").forAtivo(true)
                .endereco(Endereco.builder().id(2).endCidade("Campinas").endEstado("SP").build())
                .build();

        FornecedorResponse resposta = mapper.toResponse(fornecedor);

        assertEquals(4, resposta.getId());
        assertEquals("Distribuidora Alfa", resposta.getNome());
        assertEquals("12345678000190", resposta.getCnpj());
        assertEquals(2, resposta.getEnderecoId());
        assertEquals("Campinas", resposta.getCidade());
        assertEquals("SP", resposta.getEstado());
        assertEquals(true, resposta.getAtivo());
    }

    @Test
    void resumoNaoExpoeEmailNemEndereco() {
        FornecedorResumoResponse resumo = mapper.toResumoResponse(
                Fornecedor.builder().id(4).forNome("Distribuidora Alfa")
                        .forCnpj("12345678000190").forTelefone("19999999999").forAtivo(false).build());

        assertEquals(4, resumo.getId());
        assertEquals("Distribuidora Alfa", resumo.getNome());
        assertEquals("12345678000190", resumo.getCnpj());
        assertEquals(false, resumo.getAtivo());
    }

    @Test
    void atualizacaoPreservaIdStatusECriacao() {
        Fornecedor fornecedor = Fornecedor.builder().id(4).forNome("Antigo")
                .forAtivo(false).build();
        Endereco endereco = Endereco.builder().id(3).build();

        mapper.updateEntity(fornecedor, request(), endereco);

        assertEquals(4, fornecedor.getId());
        assertEquals("Distribuidora Alfa", fornecedor.getForNome());
        assertEquals(endereco, fornecedor.getEndereco());
        assertEquals(false, fornecedor.getForAtivo());
    }

    private static FornecedorRequest request() {
        return FornecedorRequest.builder()
                .nome("Distribuidora Alfa").nomeFantasia("Alfa")
                .cnpj("12345678000190").telefone("19999999999")
                .email("contato@alfa.com").contatoResponsavel("Ana").enderecoId(2).build();
    }
}

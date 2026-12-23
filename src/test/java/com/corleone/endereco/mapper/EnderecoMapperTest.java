package com.corleone.endereco.mapper;

import com.corleone.endereco.dto.EnderecoRequest;
import com.corleone.endereco.dto.EnderecoResponse;
import com.corleone.endereco.dto.EnderecoResumoResponse;
import com.corleone.endereco.entity.Endereco;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EnderecoMapperTest {

    private final EnderecoMapper mapper = new EnderecoMapperImpl();

    @Test
    void entidadeNovaMapeiaCamposDaRequestSemId() {
        Endereco endereco = mapper.toEntity(EnderecoRequest.builder()
                .logradouro("Rua A").numero(10).complemento("Apto 2")
                .bairro("Centro").cidade("Campinas").estado("SP").build());

        assertNull(endereco.getId());
        assertEquals("Rua A", endereco.getEndLogradouro());
        assertEquals(10, endereco.getEndNumero());
        assertEquals("Apto 2", endereco.getEndComplemento());
        assertEquals("Centro", endereco.getEndBairro());
        assertEquals("Campinas", endereco.getEndCidade());
        assertEquals("SP", endereco.getEndEstado());
    }

    @Test
    void respostaCompletaMapeiaTodosOsCampos() {
        Endereco endereco = Endereco.builder().id(4).endLogradouro("Rua A").endNumero(10)
                .endComplemento("Apto 2").endBairro("Centro").endCidade("Campinas").endEstado("SP").build();

        EnderecoResponse resposta = mapper.toResponse(endereco);

        assertEquals(4, resposta.getId());
        assertEquals("Rua A", resposta.getLogradouro());
        assertEquals(10, resposta.getNumero());
        assertEquals("Apto 2", resposta.getComplemento());
        assertEquals("Centro", resposta.getBairro());
        assertEquals("Campinas", resposta.getCidade());
        assertEquals("SP", resposta.getEstado());
    }

    @Test
    void resumoNaoExpoeComplemento() {
        EnderecoResumoResponse resumo = mapper.toResumoResponse(
                Endereco.builder().id(4).endLogradouro("Rua A").endNumero(10)
                        .endComplemento("Apto 2").endBairro("Centro").endCidade("Campinas").endEstado("SP").build());

        assertEquals(4, resumo.getId());
        assertEquals("Rua A", resumo.getLogradouro());
        assertEquals(10, resumo.getNumero());
        assertEquals("Centro", resumo.getBairro());
        assertEquals("Campinas", resumo.getCidade());
        assertEquals("SP", resumo.getEstado());
    }

    @Test
    void atualizacaoSubstituiCamposEPreservaId() {
        Endereco endereco = Endereco.builder().id(4).endLogradouro("Rua A")
                .endNumero(10).endBairro("Centro").endCidade("Campinas").endEstado("SP").build();

        mapper.updateEntity(endereco, EnderecoRequest.builder()
                .logradouro("Rua B").numero(20).bairro("Jardim").cidade("São Paulo").estado("RJ").build());

        assertEquals(4, endereco.getId());
        assertEquals("Rua B", endereco.getEndLogradouro());
        assertEquals(20, endereco.getEndNumero());
        assertEquals("Jardim", endereco.getEndBairro());
        assertEquals("São Paulo", endereco.getEndCidade());
        assertEquals("RJ", endereco.getEndEstado());
    }
}

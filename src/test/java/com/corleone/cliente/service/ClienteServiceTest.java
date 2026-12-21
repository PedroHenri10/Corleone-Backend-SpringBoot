package com.corleone.cliente.service;

import com.corleone.cliente.dto.ClienteFiltro;
import com.corleone.cliente.dto.ClienteRequest;
import com.corleone.cliente.dto.ClienteResponse;
import com.corleone.cliente.dto.ClienteResumoResponse;
import com.corleone.cliente.entity.Cliente;
import com.corleone.cliente.mapper.ClienteMapper;
import com.corleone.cliente.repository.ClienteRepository;
import com.corleone.cliente.validator.ClienteValidator;
import com.corleone.endereco.entity.Endereco;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock ClienteRepository repository;
    @Mock ClienteMapper mapper;
    @Mock ClienteValidator validator;
    @InjectMocks ClienteService service;

    @Test
    void criarNormalizaEmailENomeERegistraDatas() {
        ClienteRequest request = request("  Ana  ", " ANA@EMAIL.COM ");
        Endereco endereco = Endereco.builder().id(8).build();
        Cliente cliente = Cliente.builder().nome("Ana").email("ana@email.com").build();
        ClienteResponse resposta = ClienteResponse.builder().id(4).nome("Ana").ativo(true).build();
        when(validator.validarEndereco(8)).thenReturn(endereco);
        when(mapper.toEntity(request, endereco)).thenReturn(cliente);
        when(repository.save(cliente)).thenAnswer(invocacao -> {
            Cliente salvo = invocacao.getArgument(0);
            salvo.setId(4);
            return salvo;
        });
        when(mapper.toResponse(cliente)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.criar(request));

        assertEquals("Ana", request.getNome());
        assertEquals("ana@email.com", request.getEmail());
        assertEquals(true, cliente.getAtivo());
        assertFalse(cliente.getDataCriacao().isBefore(antes.minusSeconds(5)));
        assertFalse(cliente.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarEmailCadastro("ana@email.com");
    }

    @Test
    void criarNaoConsultaEnderecoNemSalvaEmailDuplicado() {
        doThrow(new BusinessException(ErrorEnum.EMAIL_JA_CADASTRADO))
                .when(validator).validarEmailCadastro("ana@email.com");

        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.criar(request("Ana", " ANA@EMAIL.COM "))).getErrorEnum());

        verify(validator, never()).validarEndereco(any());
        verify(repository, never()).save(any());
    }

    @Test
    void atualizarNormalizaEmailAtualizaEnderecoEData() {
        ClienteRequest request = request("Ana", " NEW@EMAIL.COM ");
        Cliente cliente = Cliente.builder().id(4).email("old@email.com").ativo(true).build();
        Endereco endereco = Endereco.builder().id(8).build();
        ClienteResponse resposta = ClienteResponse.builder().id(4).email("new@email.com").build();
        when(validator.validarCliente(4)).thenReturn(cliente);
        when(validator.validarEndereco(8)).thenReturn(endereco);
        when(repository.save(cliente)).thenReturn(cliente);
        when(mapper.toResponse(cliente)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("new@email.com", request.getEmail());
        assertFalse(cliente.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarEmailAtualizacao(4, "new@email.com");
        verify(mapper).updateEntity(cliente, request, endereco);
    }

    @Test
    void atualizarNaoSalvaEmailDeOutroCliente() {
        when(validator.validarCliente(4)).thenReturn(Cliente.builder().id(4).build());
        doThrow(new BusinessException(ErrorEnum.EMAIL_JA_CADASTRADO))
                .when(validator).validarEmailAtualizacao(4, "ana@email.com");

        assertEquals(ErrorEnum.EMAIL_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.atualizar(4, request("Ana", "ana@email.com"))).getErrorEnum());

        verify(validator, never()).validarEndereco(any());
        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveClienteExistente() {
        Cliente cliente = Cliente.builder().id(4).build();
        ClienteResponse resposta = ClienteResponse.builder().id(4).build();
        when(validator.validarCliente(4)).thenReturn(cliente);
        when(mapper.toResponse(cliente)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(4));
    }

    @Test
    void listarEncaminhaFiltroEPaginaAoRepositorio() {
        ClienteFiltro filtro = ClienteFiltro.builder().nome("Ana").ativo(true).build();
        Pageable pagina = PageRequest.of(1, 10);
        when(repository.findAll(any(Specification.class), eq(pagina)))
                .thenReturn(new PageImpl<>(List.of(Cliente.builder().id(4).build())));
        when(mapper.toResumoResponse(any(Cliente.class)))
                .thenReturn(ClienteResumoResponse.builder().id(4).nome("Ana").build());

        assertEquals(4, service.listar(filtro, pagina).getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void listarComFiltroNuloContinuaUsandoSomenteAtivos() {
        Pageable pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), eq(pagina))).thenReturn(new PageImpl<>(List.of()));

        service.listar(null, pagina);

        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void desativarMarcaClienteComoInativoESalva() {
        Cliente cliente = Cliente.builder().id(4).ativo(true).build();
        when(validator.validarCliente(4)).thenReturn(cliente);

        service.desativar(4);

        assertEquals(false, cliente.getAtivo());
        assertFalse(cliente.getDataAtualizacao().isBefore(LocalDateTime.now(DateUtils.BR_ZONE).minusSeconds(5)));
        verify(repository).save(cliente);
    }

    @Test
    void desativarRecusaClienteJaInativo() {
        when(validator.validarCliente(4)).thenReturn(Cliente.builder().id(4).ativo(false).build());

        assertEquals(ErrorEnum.CLIENTE_INATIVO, assertThrows(BusinessException.class,
                () -> service.desativar(4)).getErrorEnum());
        verify(repository, never()).save(any());
    }

    private static ClienteRequest request(String nome, String email) {
        return ClienteRequest.builder()
                .nome(nome).telefone1("(19) 99999-9999").email(email).status("ATIVO").enderecoId(8).build();
    }
}

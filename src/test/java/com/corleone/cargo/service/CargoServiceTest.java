package com.corleone.cargo.service;

import com.corleone.cargo.dto.CargoRequest;
import com.corleone.cargo.dto.CargoResponse;
import com.corleone.cargo.entity.Cargo;
import com.corleone.cargo.mapper.CargoMapper;
import com.corleone.cargo.repository.CargoRepository;
import com.corleone.cargo.validator.CargoValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.util.DateUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class CargoServiceTest {

    @Mock CargoRepository repository;
    @Mock CargoMapper mapper;
    @Mock CargoValidator validator;
    @InjectMocks CargoService service;

    @Test
    void criarCortaNomeAtivaERegistraDatas() {
        CargoRequest request = request("  Gerente  ");
        Cargo cargo = Cargo.builder().nome("Gerente").salarioBase(new BigDecimal("3500.00")).build();
        CargoResponse resposta = CargoResponse.builder().id(4).nome("Gerente").ativo(true).build();
        when(mapper.toEntity(request)).thenReturn(cargo);
        when(repository.save(cargo)).thenAnswer(invocacao -> {
            Cargo salvo = invocacao.getArgument(0);
            salvo.setId(4);
            return salvo;
        });
        when(mapper.toResponse(cargo)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.criar(request));

        assertEquals("Gerente", request.getNome());
        assertEquals(true, cargo.getAtivo());
        assertFalse(cargo.getDataCriacao().isBefore(antes.minusSeconds(5)));
        assertFalse(cargo.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarNomeCadastro("Gerente");
    }

    @Test
    void criarNaoSalvaNomeDuplicado() {
        doThrow(new BusinessException(ErrorEnum.CARGO_JA_CADASTRADO))
                .when(validator).validarNomeCadastro("Gerente");

        assertEquals(ErrorEnum.CARGO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.criar(request("Gerente"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void atualizarCortaNomeAtualizaDadosSemAlterarAtivo() {
        CargoRequest request = request("  Coordenador  ");
        Cargo cargo = Cargo.builder().id(4).nome("Gerente").ativo(true).build();
        CargoResponse resposta = CargoResponse.builder().id(4).nome("Coordenador").ativo(true).build();
        when(validator.validarCargo(4)).thenReturn(cargo);
        when(repository.save(cargo)).thenReturn(cargo);
        when(mapper.toResponse(cargo)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.atualizar(4, request));

        assertEquals("Coordenador", request.getNome());
        assertFalse(cargo.getDataAtualizacao().isBefore(antes.minusSeconds(5)));
        verify(validator).validarNomeAtualizacao(4, "Coordenador");
        verify(mapper).updateEntity(cargo, request);
    }

    @Test
    void atualizarNaoSalvaNomeDeOutroCargo() {
        when(validator.validarCargo(4)).thenReturn(Cargo.builder().id(4).ativo(true).build());
        doThrow(new BusinessException(ErrorEnum.CARGO_JA_CADASTRADO))
                .when(validator).validarNomeAtualizacao(4, "Gerente");

        assertEquals(ErrorEnum.CARGO_JA_CADASTRADO, assertThrows(BusinessException.class,
                () -> service.atualizar(4, request("Gerente"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveCargoExistente() {
        Cargo cargo = Cargo.builder().id(4).build();
        CargoResponse resposta = CargoResponse.builder().id(4).build();
        when(validator.validarCargo(4)).thenReturn(cargo);
        when(mapper.toResponse(cargo)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(4));
    }

    @Test
    void listarConsultaSomenteCargosAtivos() {
        when(repository.findByAtivoTrue()).thenReturn(List.of(Cargo.builder().id(4).nome("Gerente").build()));
        when(mapper.toResponse(any(Cargo.class))).thenReturn(CargoResponse.builder().id(4).nome("Gerente").build());

        assertEquals("Gerente", service.listar().getFirst().getNome());
        verify(repository).findByAtivoTrue();
    }

    @Test
    void desativarMarcaCargoComoInativo() {
        Cargo cargo = Cargo.builder().id(4).ativo(true).build();
        when(validator.validarCargo(4)).thenReturn(cargo);

        service.desativar(4);

        assertEquals(false, cargo.getAtivo());
        assertFalse(cargo.getDataAtualizacao().isBefore(LocalDateTime.now(DateUtils.BR_ZONE).minusSeconds(5)));
    }

    @Test
    void desativarRecusaCargoJaInativo() {
        when(validator.validarCargo(4)).thenReturn(Cargo.builder().id(4).ativo(false).build());

        assertEquals(ErrorEnum.CARGO_INATIVO, assertThrows(BusinessException.class,
                () -> service.desativar(4)).getErrorEnum());
    }

    private static CargoRequest request(String nome) {
        return CargoRequest.builder()
                .nome(nome)
                .descricao("Responsável pelo turno")
                .salarioBase(new BigDecimal("3500.00"))
                .build();
    }
}

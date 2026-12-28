package com.corleone.mesa.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.mapper.MesaMapper;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.mesa.validator.MesaValidator;
import com.corleone.shared.enums.StatusMesa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MesaServiceStatusTest {

    @Mock MesaRepository repository;
    @Mock MesaMapper mapper;
    @Mock MesaValidator validator;
    @InjectMocks MesaService service;

    @Test
    void abrirMudaStatusParaOcupada() {
        Mesa mesa = Mesa.builder().id(10).ativo(true).status(StatusMesa.LIVRE).build();
        when(validator.validarMesa(10)).thenReturn(mesa);
        when(repository.save(mesa)).thenReturn(mesa);
        when(mapper.toResponse(mesa)).thenReturn(MesaResponse.builder().id(10).status(StatusMesa.OCUPADA).build());

        service.abrirMesa(10);

        assertEquals(StatusMesa.OCUPADA, mesa.getStatus());
        verify(validator).validarPodeAbrir(mesa);
        verify(repository).save(mesa);
    }

    @Test
    void fecharReservarECancelarAplicamStatusEsperado() {
        Mesa ocupada = Mesa.builder().id(10).ativo(true).status(StatusMesa.OCUPADA).build();
        Mesa livre = Mesa.builder().id(11).ativo(true).status(StatusMesa.LIVRE).build();
        Mesa reservada = Mesa.builder().id(12).ativo(true).status(StatusMesa.RESERVADA).build();
        when(validator.validarMesa(10)).thenReturn(ocupada);
        when(validator.validarMesa(11)).thenReturn(livre);
        when(validator.validarMesa(12)).thenReturn(reservada);
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(MesaResponse.builder().build());

        service.fecharMesa(10);
        service.reservarMesa(11);
        service.cancelarReserva(12);

        assertEquals(StatusMesa.LIVRE, ocupada.getStatus());
        assertEquals(StatusMesa.RESERVADA, livre.getStatus());
        assertEquals(StatusMesa.LIVRE, reservada.getStatus());
    }

    @Test
    void desativarMarcaComoInativaQuandoEstaLivre() {
        Mesa mesa = Mesa.builder().id(10).ativo(true).status(StatusMesa.LIVRE).build();
        when(validator.validarMesa(10)).thenReturn(mesa);

        service.desativar(10);

        assertEquals(false, mesa.getAtivo());
        verify(validator).validarPodeDesativar(mesa);
        verify(repository).save(mesa);
    }

    @Test
    void transicaoInvalidaNaoGrava() {
        Mesa mesa = Mesa.builder().id(10).ativo(true).status(StatusMesa.OCUPADA).build();
        when(validator.validarMesa(10)).thenReturn(mesa);
        doThrow(new BusinessException(ErrorEnum.MESA_NAO_DISPONIVEL)).when(validator).validarPodeAbrir(mesa);

        assertEquals(ErrorEnum.MESA_NAO_DISPONIVEL, assertThrows(BusinessException.class,
                () -> service.abrirMesa(10)).getErrorEnum());
        verify(repository, never()).save(any());
    }
}

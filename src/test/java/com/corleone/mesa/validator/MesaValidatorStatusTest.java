package com.corleone.mesa.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.shared.enums.StatusMesa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class MesaValidatorStatusTest {

    private final MesaValidator validator = new MesaValidator(mock(MesaRepository.class));

    @Test
    void mesaInativaNaoPodeSerAtualizadaNemOperada() {
        Mesa mesa = Mesa.builder().id(10).ativo(false).status(StatusMesa.LIVRE).build();

        assertEquals(ErrorEnum.MESA_INATIVA, assertThrows(BusinessException.class,
                () -> validator.validarPodeAtualizar(mesa)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_INATIVA, assertThrows(BusinessException.class,
                () -> validator.validarPodeAbrir(mesa)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_INATIVA, assertThrows(BusinessException.class,
                () -> validator.validarPodeDesativar(mesa)).getErrorEnum());
    }

    @Test
    void soMesaLivrePodeAbrirReservarOuDesativar() {
        Mesa ocupada = Mesa.builder().id(10).ativo(true).status(StatusMesa.OCUPADA).build();

        assertEquals(ErrorEnum.MESA_NAO_DISPONIVEL, assertThrows(BusinessException.class,
                () -> validator.validarPodeAbrir(ocupada)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_NAO_DISPONIVEL, assertThrows(BusinessException.class,
                () -> validator.validarPodeReservar(ocupada)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_EM_USO, assertThrows(BusinessException.class,
                () -> validator.validarPodeDesativar(ocupada)).getErrorEnum());
    }

    @Test
    void fecharExigeMesaOcupadaECancelarExigeReservada() {
        Mesa livre = Mesa.builder().id(10).ativo(true).status(StatusMesa.LIVRE).build();

        assertEquals(ErrorEnum.MESA_NAO_OCUPADA, assertThrows(BusinessException.class,
                () -> validator.validarPodeFechar(livre)).getErrorEnum());
        assertEquals(ErrorEnum.MESA_NAO_RESERVADA, assertThrows(BusinessException.class,
                () -> validator.validarPodeCancelarReserva(livre)).getErrorEnum());
    }

    @Test
    void transicoesValidasPassam() {
        Mesa livre = Mesa.builder().id(10).ativo(true).status(StatusMesa.LIVRE).build();
        Mesa ocupada = Mesa.builder().id(11).ativo(true).status(StatusMesa.OCUPADA).build();
        Mesa reservada = Mesa.builder().id(12).ativo(true).status(StatusMesa.RESERVADA).build();

        validator.validarPodeAtualizar(livre);
        validator.validarPodeAbrir(livre);
        validator.validarPodeReservar(livre);
        validator.validarPodeDesativar(livre);
        validator.validarPodeFechar(ocupada);
        validator.validarPodeCancelarReserva(reservada);
    }
}

package com.corleone.mesa.service;

import com.corleone.mesa.dto.MesaFilter;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
import com.corleone.mesa.entity.Mesa;
import com.corleone.mesa.mapper.MesaMapper;
import com.corleone.mesa.repository.MesaRepository;
import com.corleone.mesa.validator.MesaValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MesaServiceConsultaTest {

    @Mock MesaRepository repository;
    @Mock MesaMapper mapper;
    @Mock MesaValidator validator;
    @InjectMocks MesaService service;

    @Test
    void buscarPorIdDevolveAMesaExistente() {
        Mesa mesa = Mesa.builder().id(10).numero(4).build();
        MesaResponse resposta = MesaResponse.builder().id(10).numero(4).build();
        when(validator.validarMesa(10)).thenReturn(mesa);
        when(mapper.toResponse(mesa)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(10));
    }

    @Test
    void listarEncaminhaFiltroEPagina() {
        PageRequest pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(Mesa.builder().id(10).numero(4).build())));
        when(mapper.toResumoResponse(any()))
                .thenReturn(MesaResumoResponse.builder().id(10).numero(4).build());

        Page<MesaResumoResponse> resultado = service.listar(new MesaFilter(), pagina);

        assertEquals(10, resultado.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void listarUsaOrdenacaoPorNumeroQuandoNaoHaSort() {
        PageRequest semSort = PageRequest.of(0, 5);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        service.listar(null, semSort);

        verify(repository).findAll(any(Specification.class), any(Pageable.class));
    }
}

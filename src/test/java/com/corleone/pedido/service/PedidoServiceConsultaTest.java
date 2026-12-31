package com.corleone.pedido.service;

import com.corleone.pedido.dto.PedidoFilter;
import com.corleone.pedido.dto.PedidoResponse;
import com.corleone.pedido.dto.PedidoResumoResponse;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.mapper.PedidoMapper;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.pedido.validator.PedidoValidator;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceConsultaTest {

    @Mock PedidoRepository repository;
    @Mock PedidoMapper mapper;
    @Mock PedidoValidator validator;
    @Mock HistoricoPedidoService historicoPedidoService;
    @Mock ItemPedidoService itemPedidoService;
    @InjectMocks PedidoService service;

    @Test
    void buscarPorIdDevolveOPedidoExistente() {
        Pedido pedido = Pedido.builder().id(7).build();
        PedidoResponse resposta = PedidoResponse.builder().id(7).build();
        when(validator.validarPedido(7)).thenReturn(pedido);
        when(mapper.toResponse(pedido)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(7));
    }

    @Test
    void listarEncaminhaFiltroEPagina() {
        PageRequest pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(Pedido.builder().id(7).build())));
        when(mapper.toResumoResponse(any()))
                .thenReturn(PedidoResumoResponse.builder().id(7).build());

        Page<PedidoResumoResponse> resultado = service.listar(new PedidoFilter(), pagina);

        assertEquals(7, resultado.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), any(Pageable.class));
    }
}

package com.corleone.pagamento.service;

import com.corleone.pagamento.dto.PagamentoFilter;
import com.corleone.pagamento.dto.PagamentoResponse;
import com.corleone.pagamento.dto.PagamentoResumoResponse;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.mapper.PagamentoMapper;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pagamento.validator.PagamentoValidator;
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
class PagamentoServiceConsultaTest {

    @Mock PagamentoRepository repository;
    @Mock PagamentoMapper mapper;
    @Mock PagamentoValidator validator;
    @InjectMocks PagamentoService service;

    @Test
    void buscarPorIdDevolveOPagamentoExistente() {
        Pagamento pagamento = Pagamento.builder().id(1).nome("Pix").build();
        PagamentoResponse resposta = PagamentoResponse.builder().id(1).nome("Pix").build();
        when(validator.validarPagamento(1)).thenReturn(pagamento);
        when(mapper.toResponse(pagamento)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(1));
    }

    @Test
    void listarEncaminhaFiltroEPagina() {
        PageRequest pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(Pagamento.builder().id(1).nome("Pix").build())));
        when(mapper.toResumoResponse(any()))
                .thenReturn(PagamentoResumoResponse.builder().id(1).nome("Pix").build());

        Page<PagamentoResumoResponse> resultado = service.listar(new PagamentoFilter(), pagina);

        assertEquals(1, resultado.getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), any(Pageable.class));
    }
}

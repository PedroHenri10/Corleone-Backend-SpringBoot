package com.corleone.caixa.service;

import com.corleone.caixa.dto.LancamentoCaixaFilter;
import com.corleone.caixa.dto.LancamentoCaixaRequest;
import com.corleone.caixa.dto.LancamentoCaixaResponse;
import com.corleone.caixa.dto.LancamentoCaixaResumoResponse;
import com.corleone.caixa.entity.Caixa;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.caixa.mapper.CaixaMapper;
import com.corleone.caixa.repository.LancamentoCaixaRepository;
import com.corleone.caixa.validator.CaixaValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pagamento.repository.PagamentoRepository;
import com.corleone.pedido.entity.Pedido;
import com.corleone.pedido.repository.PedidoRepository;
import com.corleone.shared.enums.StatusCaixa;
import com.corleone.shared.enums.TipoLancamentoCaixa;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
class LancamentoCaixaServiceTest {

    @Mock LancamentoCaixaRepository repository;
    @Mock CaixaValidator validator;
    @Mock CaixaMapper mapper;
    @Mock FuncionarioRepository funcionarioRepository;
    @Mock PedidoRepository pedidoRepository;
    @Mock PagamentoRepository pagamentoRepository;
    @InjectMocks LancamentoCaixaService service;

    @Test
    void criarGravaDataEVinculosOpcionais() {
        LancamentoCaixaRequest request = pedido(25, 2);
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).build();
        Funcionario funcionario = Funcionario.builder().funId(10).funNome("Ana").build();
        Pedido pedido = Pedido.builder().id(25).build();
        Pagamento pagamento = Pagamento.builder().id(2).nome("Dinheiro").build();
        LancamentoCaixa entidade = LancamentoCaixa.builder().valor(new BigDecimal("50.00")).build();
        LancamentoCaixaResponse resposta = LancamentoCaixaResponse.builder().id(7).build();
        when(validator.validarCaixa(1)).thenReturn(caixa);
        when(validator.validarFuncionario(10)).thenReturn(funcionario);
        when(pedidoRepository.findById(25)).thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findById(2)).thenReturn(Optional.of(pagamento));
        when(mapper.toEntity(request, caixa, funcionario, pedido, pagamento)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            LancamentoCaixa salvo = invocacao.getArgument(0);
            salvo.setId(7);
            return salvo;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.criar(request));

        assertEquals(7, entidade.getId());
        assertFalse(entidade.getData().isBefore(antes.minusSeconds(5)));
        verify(validator).validarLancamentoPermitido(caixa);
    }

    @Test
    void criarSemPedidoNemPagamentoNaoConsultaEssesCadastros() {
        LancamentoCaixaRequest request = pedido(null, null);
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).build();
        Funcionario funcionario = Funcionario.builder().funId(10).build();
        LancamentoCaixa entidade = LancamentoCaixa.builder().build();
        when(validator.validarCaixa(1)).thenReturn(caixa);
        when(validator.validarFuncionario(10)).thenReturn(funcionario);
        when(mapper.toEntity(request, caixa, funcionario, null, null)).thenReturn(entidade);
        when(repository.save(entidade)).thenReturn(entidade);
        when(mapper.toResponse(entidade)).thenReturn(LancamentoCaixaResponse.builder().build());

        service.criar(request);

        verify(pedidoRepository, never()).findById(any());
        verify(pagamentoRepository, never()).findById(any());
    }

    @Test
    void criarParaQuandoOCaixaNaoEstaAberto() {
        when(validator.validarCaixa(1)).thenReturn(Caixa.builder().id(1).status(StatusCaixa.FECHADO).build());
        doThrow(new BusinessException(ErrorEnum.CAIXA_NAO_ABERTO)).when(validator).validarLancamentoPermitido(any());

        assertEquals(ErrorEnum.CAIXA_NAO_ABERTO, assertThrows(BusinessException.class,
                () -> service.criar(pedido(null, null))).getErrorEnum());

        verify(validator, never()).validarFuncionario(any());
        verify(repository, never()).save(any());
    }

    @Test
    void criarRecusaPedidoEPagamentoInexistentes() {
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).build();
        when(validator.validarCaixa(1)).thenReturn(caixa);
        when(validator.validarFuncionario(10)).thenReturn(Funcionario.builder().funId(10).build());
        when(pedidoRepository.findById(25)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.PEDIDO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> service.criar(pedido(25, null))).getErrorEnum());

        when(pedidoRepository.findById(25)).thenReturn(Optional.of(Pedido.builder().id(25).build()));
        when(pagamentoRepository.findById(2)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.PAGAMENTO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> service.criar(pedido(25, 2))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void buscarPorIdDevolveOLancamentoExistente() {
        LancamentoCaixa existente = LancamentoCaixa.builder().id(7).build();
        LancamentoCaixaResponse resposta = LancamentoCaixaResponse.builder().id(7).build();
        when(validator.validarLancamento(7)).thenReturn(existente);
        when(mapper.toResponse(existente)).thenReturn(resposta);

        assertSame(resposta, service.buscarPorId(7));
    }

    @Test
    void listarEncaminhaFiltroEPaginaSemReordenar() {
        LancamentoCaixaFilter filtro = LancamentoCaixaFilter.builder().tipo(TipoLancamentoCaixa.SANGRIA).build();
        Pageable pagina = PageRequest.of(0, 10);
        when(repository.findAll(any(Specification.class), eq(pagina)))
                .thenReturn(new PageImpl<>(List.of(LancamentoCaixa.builder().id(7).build())));
        when(mapper.toResumoResponse(any(LancamentoCaixa.class))).thenReturn(LancamentoCaixaResumoResponse.builder().id(7).build());

        assertEquals(7, service.listar(filtro, pagina).getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void listarPorCaixaDevolveOQueORepositorioEncontrar() {
        when(repository.findByCaixaId(1)).thenReturn(List.of(LancamentoCaixa.builder().id(7).build()));
        when(mapper.toResumoResponse(any(LancamentoCaixa.class)))
                .thenReturn(LancamentoCaixaResumoResponse.builder().id(7).tipo(TipoLancamentoCaixa.ENTRADA).build());

        assertEquals(TipoLancamentoCaixa.ENTRADA, service.listarPorCaixa(1).getFirst().getTipo());
        verify(validator, never()).validarCaixa(any());
    }

    private static LancamentoCaixaRequest pedido(Integer pedidoId, Integer pagamentoId) {
        return LancamentoCaixaRequest.builder()
                .caixaId(1)
                .funcionarioId(10)
                .pedidoId(pedidoId)
                .pagamentoId(pagamentoId)
                .tipo(TipoLancamentoCaixa.SANGRIA)
                .valor(new BigDecimal("50.00"))
                .build();
    }
}

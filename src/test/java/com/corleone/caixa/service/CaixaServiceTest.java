package com.corleone.caixa.service;

import com.corleone.caixa.dto.CaixaFilter;
import com.corleone.caixa.dto.CaixaRequest;
import com.corleone.caixa.dto.CaixaResponse;
import com.corleone.caixa.dto.CaixaResumoResponse;
import com.corleone.caixa.entity.Caixa;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.caixa.mapper.CaixaMapper;
import com.corleone.caixa.repository.CaixaRepository;
import com.corleone.caixa.validator.CaixaValidator;
import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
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
class CaixaServiceTest {

    @Mock CaixaRepository repository;
    @Mock CaixaMapper mapper;
    @Mock CaixaValidator validator;
    @InjectMocks CaixaService service;

    @Test
    void abrirGravaCaixaAbertoComDataDeSaoPaulo() {
        CaixaRequest request = CaixaRequest.builder().funcionarioId(10).valorAbertura(new BigDecimal("150.00")).build();
        Funcionario funcionario = Funcionario.builder().funId(10).funNome("Ana").build();
        Caixa entidade = Caixa.builder().valorAbertura(new BigDecimal("150.00")).build();
        CaixaResponse resposta = CaixaResponse.builder().id(1).status(StatusCaixa.ABERTO).build();
        when(validator.validarFuncionario(10)).thenReturn(funcionario);
        when(mapper.toEntity(request, funcionario)).thenReturn(entidade);
        when(repository.save(entidade)).thenAnswer(invocacao -> {
            Caixa salva = invocacao.getArgument(0);
            salva.setId(1);
            return salva;
        });
        when(mapper.toResponse(entidade)).thenReturn(resposta);
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        assertSame(resposta, service.abrir(request));

        assertEquals(StatusCaixa.ABERTO, entidade.getStatus());
        assertEquals(1, entidade.getId());
        assertFalse(entidade.getDataAbertura().isBefore(antes.minusSeconds(5)));
        verify(validator).validarFuncionarioSemCaixaAberto(10);
        verify(validator).validarValorAbertura(new BigDecimal("150.00"));
    }

    @Test
    void abrirParaQuandoOFuncionarioJaTemCaixaAberto() {
        when(validator.validarFuncionario(10)).thenReturn(Funcionario.builder().funId(10).build());
        doThrow(new BusinessException(ErrorEnum.CAIXA_JA_ABERTO)).when(validator).validarFuncionarioSemCaixaAberto(10);

        assertEquals(ErrorEnum.CAIXA_JA_ABERTO, assertThrows(BusinessException.class,
                () -> service.abrir(CaixaRequest.builder().funcionarioId(10).valorAbertura(new BigDecimal("10")).build())).getErrorEnum());

        verify(validator, never()).validarValorAbertura(any());
        verify(repository, never()).save(any());
    }

    @Test
    void fecharSomaEntradasESubtraiSaidas() {
        Caixa caixa = Caixa.builder()
                .id(1)
                .status(StatusCaixa.ABERTO)
                .valorAbertura(new BigDecimal("100.00"))
                .lancamentos(List.of(
                        movimento(TipoLancamentoCaixa.ENTRADA, "50.00"),
                        movimento(TipoLancamentoCaixa.SAIDA, "20.00"),
                        movimento(TipoLancamentoCaixa.SANGRIA, "10.00"),
                        movimento(TipoLancamentoCaixa.SUPRIMENTO, "5.00")))
                .build();
        when(validator.validarCaixa(1)).thenReturn(caixa);
        when(repository.save(caixa)).thenReturn(caixa);
        when(mapper.toResponse(caixa)).thenReturn(CaixaResponse.builder().id(1).build());
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        service.fechar(1, new BigDecimal("130.00"));

        assertEquals(0, new BigDecimal("125.00").compareTo(caixa.getValorSistema()));
        assertEquals(0, new BigDecimal("5.00").compareTo(caixa.getDiferenca()));
        assertEquals(0, new BigDecimal("130.00").compareTo(caixa.getValorFechamento()));
        assertEquals(StatusCaixa.FECHADO, caixa.getStatus());
        assertFalse(caixa.getDataFechamento().isBefore(antes.minusSeconds(5)));
    }

    @Test
    void fecharSemMovimentoUsaOValorDeAbertura() {
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).valorAbertura(new BigDecimal("80.00")).build();
        when(validator.validarCaixa(1)).thenReturn(caixa);
        when(repository.save(caixa)).thenReturn(caixa);
        when(mapper.toResponse(caixa)).thenReturn(CaixaResponse.builder().id(1).build());

        service.fechar(1, new BigDecimal("80.00"));

        assertEquals(0, new BigDecimal("80.00").compareTo(caixa.getValorSistema()));
        assertEquals(0, BigDecimal.ZERO.compareTo(caixa.getDiferenca()));
    }

    @Test
    void fecharNaoSalvaCaixaQueNaoEstaAberto() {
        when(validator.validarCaixa(1)).thenReturn(Caixa.builder().id(1).status(StatusCaixa.FECHADO).build());
        doThrow(new BusinessException(ErrorEnum.CAIXA_NAO_ABERTO)).when(validator).validarCaixaAberto(any());

        assertEquals(ErrorEnum.CAIXA_NAO_ABERTO, assertThrows(BusinessException.class,
                () -> service.fechar(1, new BigDecimal("10.00"))).getErrorEnum());

        verify(repository, never()).save(any());
    }

    @Test
    void listarEncaminhaFiltroEPaginaSemReordenar() {
        CaixaFilter filtro = CaixaFilter.builder().status(StatusCaixa.ABERTO).build();
        Pageable pagina = PageRequest.of(1, 5);
        when(repository.findAll(any(Specification.class), eq(pagina)))
                .thenReturn(new PageImpl<>(List.of(Caixa.builder().id(1).build())));
        when(mapper.toResumoResponse(any(Caixa.class))).thenReturn(CaixaResumoResponse.builder().id(1).build());

        assertEquals(1, service.listar(filtro, pagina).getContent().getFirst().getId());
        verify(repository).findAll(any(Specification.class), eq(pagina));
    }

    @Test
    void listarAbertosConsultaSomenteOPredicadoDeAbertos() {
        when(repository.findAll(any(Specification.class))).thenReturn(List.of(Caixa.builder().id(2).build()));
        when(mapper.toResumoResponse(any(Caixa.class))).thenReturn(CaixaResumoResponse.builder().id(2).build());

        assertEquals(2, service.listarAbertos().getFirst().getId());
        verify(repository).findAll(any(Specification.class));
    }

    private static LancamentoCaixa movimento(TipoLancamentoCaixa tipo, String valor) {
        return LancamentoCaixa.builder().tipo(tipo).valor(new BigDecimal(valor)).build();
    }
}

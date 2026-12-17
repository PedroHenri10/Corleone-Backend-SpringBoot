package com.corleone.caixa.mapper;

import com.corleone.caixa.dto.CaixaRequest;
import com.corleone.caixa.dto.CaixaResponse;
import com.corleone.caixa.dto.CaixaResumoResponse;
import com.corleone.caixa.dto.LancamentoCaixaRequest;
import com.corleone.caixa.dto.LancamentoCaixaResponse;
import com.corleone.caixa.dto.LancamentoCaixaResumoResponse;
import com.corleone.caixa.entity.Caixa;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.pagamento.entity.Pagamento;
import com.corleone.pedido.entity.Pedido;
import com.corleone.shared.enums.StatusCaixa;
import com.corleone.shared.enums.TipoLancamentoCaixa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CaixaMapperTest {

    private final CaixaMapper mapper = new CaixaMapperImpl();

    @Test
    void aberturaCopiaValorEFuncionarioSemStatusNemFechamento() {
        Funcionario funcionario = Funcionario.builder().funId(10).funNome("Ana").build();

        Caixa caixa = mapper.toEntity(CaixaRequest.builder()
                .valorAbertura(new BigDecimal("150.00"))
                .observacao("Turno da noite")
                .build(), funcionario);

        assertNull(caixa.getId());
        assertNull(caixa.getStatus());
        assertNull(caixa.getDataAbertura());
        assertNull(caixa.getDataFechamento());
        assertNull(caixa.getValorFechamento());
        assertNull(caixa.getValorSistema());
        assertNull(caixa.getDiferenca());
        assertEquals(funcionario, caixa.getFuncionario());
        assertEquals(new BigDecimal("150.00"), caixa.getValorAbertura());
        assertEquals("Turno da noite", caixa.getObservacao());
    }

    @Test
    void respostaDoCaixaExpoeIdENomeDoFuncionario() {
        LocalDateTime abertura = LocalDateTime.of(2026, 9, 2, 18, 0);
        Caixa caixa = Caixa.builder()
                .id(1)
                .funcionario(Funcionario.builder().funId(10).funNome("Ana").build())
                .dataAbertura(abertura)
                .valorAbertura(new BigDecimal("150.00"))
                .status(StatusCaixa.ABERTO)
                .observacao("Turno")
                .build();

        CaixaResponse resposta = mapper.toResponse(caixa);
        CaixaResumoResponse resumo = mapper.toResumoResponse(caixa);

        assertEquals(10, resposta.getFuncionarioId());
        assertEquals("Ana", resposta.getFuncionario());
        assertEquals(abertura, resposta.getDataAbertura());
        assertEquals(StatusCaixa.ABERTO, resposta.getStatus());
        assertEquals("Ana", resumo.getFuncionario());
        assertEquals(StatusCaixa.ABERTO, resumo.getStatus());
    }

    @Test
    void atualizacaoPreservaStatusEId() {
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).valorAbertura(new BigDecimal("10.00")).build();
        Funcionario funcionario = Funcionario.builder().funId(11).funNome("Bia").build();

        mapper.updateEntity(caixa, CaixaRequest.builder().valorAbertura(new BigDecimal("20.00")).build(), funcionario);

        assertEquals(1, caixa.getId());
        assertEquals(StatusCaixa.ABERTO, caixa.getStatus());
        assertEquals(new BigDecimal("20.00"), caixa.getValorAbertura());
        assertEquals(funcionario, caixa.getFuncionario());
    }

    @Test
    void lancamentoCopiaTipoEVinculosSemIdNemData() {
        Caixa caixa = Caixa.builder().id(1).build();
        Funcionario funcionario = Funcionario.builder().funId(10).funNome("Ana").build();
        Pedido pedido = Pedido.builder().id(25).build();
        Pagamento pagamento = Pagamento.builder().id(2).nome("Dinheiro").build();

        LancamentoCaixa lancamento = mapper.toEntity(LancamentoCaixaRequest.builder()
                .tipo(TipoLancamentoCaixa.SANGRIA)
                .valor(new BigDecimal("50.00"))
                .descricao("Sangria")
                .build(), caixa, funcionario, pedido, pagamento);

        assertNull(lancamento.getId());
        assertNull(lancamento.getData());
        assertEquals(caixa, lancamento.getCaixa());
        assertEquals(funcionario, lancamento.getFuncionario());
        assertEquals(pedido, lancamento.getPedido());
        assertEquals(pagamento, lancamento.getPagamento());
        assertEquals(TipoLancamentoCaixa.SANGRIA, lancamento.getTipo());
        assertEquals(new BigDecimal("50.00"), lancamento.getValor());
    }

    @Test
    void respostaDoLancamentoExpoeNomesEIds() {
        LocalDateTime data = LocalDateTime.of(2026, 9, 2, 20, 15);
        LancamentoCaixa lancamento = LancamentoCaixa.builder()
                .id(7)
                .caixa(Caixa.builder().id(1).build())
                .funcionario(Funcionario.builder().funId(10).funNome("Ana").build())
                .pedido(Pedido.builder().id(25).build())
                .pagamento(Pagamento.builder().id(2).nome("Dinheiro").build())
                .tipo(TipoLancamentoCaixa.ENTRADA)
                .valor(new BigDecimal("40.00"))
                .descricao("Venda")
                .data(data)
                .build();

        LancamentoCaixaResponse resposta = mapper.toResponse(lancamento);
        LancamentoCaixaResumoResponse resumo = mapper.toResumoResponse(lancamento);

        assertEquals(1, resposta.getCaixaId());
        assertEquals(10, resposta.getFuncionarioId());
        assertEquals("Ana", resposta.getFuncionario());
        assertEquals(25, resposta.getPedidoId());
        assertEquals(2, resposta.getPagamentoId());
        assertEquals("Dinheiro", resposta.getPagamento());
        assertEquals(data, resposta.getData());
        assertEquals(1, resumo.getCaixaId());
        assertEquals("Ana", resumo.getFuncionario());
        assertEquals(TipoLancamentoCaixa.ENTRADA, resumo.getTipo());
    }
}

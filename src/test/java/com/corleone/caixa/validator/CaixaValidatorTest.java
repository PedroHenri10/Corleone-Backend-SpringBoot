package com.corleone.caixa.validator;

import com.corleone.caixa.entity.Caixa;
import com.corleone.caixa.entity.LancamentoCaixa;
import com.corleone.caixa.repository.CaixaRepository;
import com.corleone.caixa.repository.LancamentoCaixaRepository;
import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.shared.enums.StatusCaixa;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CaixaValidatorTest {

    private final CaixaRepository repository = mock(CaixaRepository.class);
    private final FuncionarioRepository funcionarioRepository = mock(FuncionarioRepository.class);
    private final LancamentoCaixaRepository lancamentoRepository = mock(LancamentoCaixaRepository.class);
    private final CaixaValidator validator = new CaixaValidator(repository, funcionarioRepository, lancamentoRepository);

    @Test
    void caixaEFuncionarioInexistentesUsamOErroDoProjeto() {
        when(repository.findById(1)).thenReturn(Optional.empty());
        when(funcionarioRepository.findById(10)).thenReturn(Optional.empty());
        when(lancamentoRepository.findById(7)).thenReturn(Optional.empty());

        assertEquals(ErrorEnum.CAIXA_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarCaixa(1)).getErrorEnum());
        assertEquals(ErrorEnum.FUNCIONARIO_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarFuncionario(10)).getErrorEnum());
        assertEquals(ErrorEnum.LANCAMENTO_CAIXA_NAO_ENCONTRADO, assertThrows(ResourceNotFoundException.class,
                () -> validator.validarLancamento(7)).getErrorEnum());
    }

    @Test
    void registrosExistentesSaoDevolvidos() {
        Caixa caixa = Caixa.builder().id(1).status(StatusCaixa.ABERTO).build();
        Funcionario funcionario = Funcionario.builder().funId(10).funNome("Ana").build();
        LancamentoCaixa lancamento = LancamentoCaixa.builder().id(7).build();
        when(repository.findById(1)).thenReturn(Optional.of(caixa));
        when(funcionarioRepository.findById(10)).thenReturn(Optional.of(funcionario));
        when(lancamentoRepository.findById(7)).thenReturn(Optional.of(lancamento));

        assertSame(caixa, validator.validarCaixa(1));
        assertSame(funcionario, validator.validarFuncionario(10));
        assertSame(lancamento, validator.validarLancamento(7));
    }

    @Test
    void funcionarioComCaixaAbertoNaoAbreOutro() {
        when(repository.existsByFuncionario_FunIdAndStatus(10, StatusCaixa.ABERTO)).thenReturn(true);

        assertEquals(ErrorEnum.CAIXA_JA_ABERTO, assertThrows(BusinessException.class,
                () -> validator.validarFuncionarioSemCaixaAberto(10)).getErrorEnum());
        verify(repository).existsByFuncionario_FunIdAndStatus(10, StatusCaixa.ABERTO);
    }

    @Test
    void funcionarioSemCaixaAbertoPodeAbrir() {
        when(repository.existsByFuncionario_FunIdAndStatus(10, StatusCaixa.ABERTO)).thenReturn(false);

        validator.validarFuncionarioSemCaixaAberto(10);
    }

    @Test
    void soCaixaAbertoAceitaFechamentoELancamento() {
        validator.validarCaixaAberto(Caixa.builder().status(StatusCaixa.ABERTO).build());
        validator.validarLancamentoPermitido(Caixa.builder().status(StatusCaixa.ABERTO).build());

        assertEquals(ErrorEnum.CAIXA_NAO_ABERTO, assertThrows(BusinessException.class,
                () -> validator.validarCaixaAberto(Caixa.builder().status(StatusCaixa.FECHADO).build())).getErrorEnum());
        assertEquals(ErrorEnum.CAIXA_NAO_ABERTO, assertThrows(BusinessException.class,
                () -> validator.validarLancamentoPermitido(Caixa.builder().status(null).build())).getErrorEnum());
    }

    @Test
    void caixaFechadoERecusadoPelaRegraEspecifica() {
        assertEquals(ErrorEnum.CAIXA_JA_FECHADO, assertThrows(BusinessException.class,
                () -> validator.validarCaixaFechado(Caixa.builder().status(StatusCaixa.FECHADO).build())).getErrorEnum());

        validator.validarCaixaFechado(Caixa.builder().status(StatusCaixa.ABERTO).build());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-0.01", "-10"})
    void valorDeAberturaNegativoOuNuloEInvalido(String valor) {
        BigDecimal abertura = valor == null ? null : new BigDecimal(valor);

        assertEquals(ErrorEnum.VALOR_ABERTURA_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarValorAbertura(abertura)).getErrorEnum());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "150.00"})
    void valorDeAberturaZeroOuPositivoEAceito(String valor) {
        validator.validarValorAbertura(new BigDecimal(valor));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-0.01"})
    void valorDeFechamentoNegativoOuNuloEInvalido(String valor) {
        BigDecimal fechamento = valor == null ? null : new BigDecimal(valor);

        assertEquals(ErrorEnum.VALOR_FECHAMENTO_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarValorFechamento(fechamento)).getErrorEnum());
    }

    @Test
    void valorDeFechamentoZeroEAceito() {
        validator.validarValorFechamento(BigDecimal.ZERO);
    }

    @Test
    void lancamentoPrecisaPertencerAoCaixaInformado() {
        Caixa caixa = Caixa.builder().id(1).build();
        validator.validarLancamentoPertenceAoCaixa(LancamentoCaixa.builder().caixa(caixa).build(), 1);

        assertEquals(ErrorEnum.LANCAMENTO_CAIXA_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarLancamentoPertenceAoCaixa(LancamentoCaixa.builder().caixa(caixa).build(), 2)).getErrorEnum());
        assertEquals(ErrorEnum.LANCAMENTO_CAIXA_INVALIDO, assertThrows(BusinessException.class,
                () -> validator.validarLancamentoPertenceAoCaixa(LancamentoCaixa.builder().build(), 1)).getErrorEnum());
    }
}

package com.corleone.auditoria.service;

import com.corleone.auditoria.AuditoriaContexto;
import com.corleone.auditoria.TokenHash;
import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.dto.LogSistemaResponse;
import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.dto.LoginHistoricoResponse;
import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.dto.SessaoUsuarioResponse;
import com.corleone.auditoria.entity.LoginHistorico;
import com.corleone.auditoria.entity.LogSistema;
import com.corleone.auditoria.entity.SessaoUsuario;
import com.corleone.auditoria.repository.LoginHistoricoRepository;
import com.corleone.auditoria.repository.LogSistemaRepository;
import com.corleone.auditoria.repository.SessaoUsuarioRepository;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.enums.AcaoLog;
import com.corleone.shared.util.DateUtils;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditoriaServiceTest {

    @Mock LogSistemaRepository logSistemaRepository;
    @Mock LoginHistoricoRepository loginHistoricoRepository;
    @Mock SessaoUsuarioRepository sessaoUsuarioRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock AuditoriaContexto contexto;
    @InjectMocks AuditoriaService service;

    @Test
    void registrarGravaLogComUsuarioEIpDoContexto() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        when(contexto.usuarioAutenticado()).thenReturn(usuario);
        when(contexto.ip()).thenReturn("203.0.113.10");

        service.registrar(AcaoLog.UPDATE, "mesa", 10, "Mesa atualizada", "{\"nome\":\"A\"}", "{\"nome\":\"B\"}");

        LogSistema log = capturarLog();
        assertEquals(usuario, log.getUsuario());
        assertEquals("admin", log.getNomeUsuario());
        assertEquals("mesa", log.getTabela());
        assertEquals(AcaoLog.UPDATE, log.getAcao());
        assertEquals(10, log.getRegistroId());
        assertEquals("Mesa atualizada", log.getDescricao());
        assertEquals("203.0.113.10", log.getIp());
        assertEquals("{\"nome\":\"A\"}", log.getValorAntigo());
        assertEquals("{\"nome\":\"B\"}", log.getValorNovo());
    }

    @Test
    void registrarSemUsuarioMantemNomeInformadoNulo() {
        when(contexto.usuarioAutenticado()).thenReturn(null);
        when(contexto.ip()).thenReturn(null);

        service.registrar(AcaoLog.INSERT, "mesa", null, "Mesa criada", null, null);

        LogSistema log = capturarLog();
        assertNull(log.getUsuario());
        assertNull(log.getNomeUsuario());
        assertNull(log.getRegistroId());
    }

    @Test
    void loginComSucessoAbreSessaoAtualizaAcessoEGravaHistoricoSemTokenAberto() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        when(contexto.ip()).thenReturn("203.0.113.10");
        when(contexto.navegador()).thenReturn("Mozilla/5.0");
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        service.registrarLoginSucesso(usuario, "token-de-teste");

        var ordem = inOrder(loginHistoricoRepository, sessaoUsuarioRepository, usuarioRepository, logSistemaRepository);
        ArgumentCaptor<LoginHistorico> historicoCaptor = ArgumentCaptor.forClass(LoginHistorico.class);
        ArgumentCaptor<SessaoUsuario> sessaoCaptor = ArgumentCaptor.forClass(SessaoUsuario.class);
        ordem.verify(loginHistoricoRepository).save(historicoCaptor.capture());
        ordem.verify(sessaoUsuarioRepository).save(sessaoCaptor.capture());
        ordem.verify(usuarioRepository).save(usuario);
        ordem.verify(logSistemaRepository).save(any(LogSistema.class));

        LoginHistorico historico = historicoCaptor.getValue();
        assertEquals(usuario, historico.getUsuario());
        assertEquals("203.0.113.10", historico.getIp());
        assertEquals("Mozilla/5.0", historico.getNavegador());

        SessaoUsuario sessao = sessaoCaptor.getValue();
        assertEquals(TokenHash.sha256("token-de-teste"), sessao.getToken());
        assertNotEquals("token-de-teste", sessao.getToken());
        assertEquals("203.0.113.10", sessao.getIp());
        assertEquals(Boolean.TRUE, sessao.getAtiva());
        assertNull(sessao.getFim());
        assertFalse(sessao.getInicio().isBefore(antes.minusSeconds(5)));

        assertEquals(sessao.getInicio(), usuario.getUltimoAcesso());
        LogSistema log = capturarLog();
        assertEquals(AcaoLog.LOGIN, log.getAcao());
        assertEquals("usuario", log.getTabela());
        assertEquals(4, log.getRegistroId());
        assertEquals("Login realizado", log.getDescricao());
        assertEquals("admin", log.getNomeUsuario());
        assertNull(log.getValorAntigo());
        assertNull(log.getValorNovo());
    }

    @Test
    void falhaDeLoginSemIdentificacaoNaoCriaHistoricoNemSessao() {
        when(contexto.ip()).thenReturn("203.0.113.10");

        service.registrarLoginFalha(null);
        service.registrarLoginFalha("   ");

        verify(usuarioRepository, never()).findByLogin(any());
        verify(loginHistoricoRepository, never()).save(any());
        verify(sessaoUsuarioRepository, never()).save(any());
        verify(usuarioRepository, never()).save(any());
        verify(logSistemaRepository, times(2)).save(any(LogSistema.class));
    }

    @Test
    void falhaDeLoginDeUsuarioDesconhecidoGravaSomenteOLog() {
        when(contexto.ip()).thenReturn("203.0.113.9");
        when(usuarioRepository.findByLogin("fantasma")).thenReturn(Optional.empty());

        service.registrarLoginFalha("fantasma");

        LogSistema log = capturarLog();
        assertNull(log.getUsuario());
        assertNull(log.getRegistroId());
        assertEquals("fantasma", log.getNomeUsuario());
        assertEquals(AcaoLog.LOGIN, log.getAcao());
        assertEquals("usuario", log.getTabela());
        assertEquals("Falha de autenticacao", log.getDescricao());
        verify(loginHistoricoRepository, never()).save(any());
        verify(sessaoUsuarioRepository, never()).save(any());
    }

    @Test
    void falhaDeLoginDeUsuarioConhecidoRelacionaORegistro() {
        Usuario usuario = Usuario.builder().id(8).login("caixa").build();
        when(contexto.ip()).thenReturn("203.0.113.9");
        when(usuarioRepository.findByLogin("caixa")).thenReturn(Optional.of(usuario));

        service.registrarLoginFalha("caixa");

        LogSistema log = capturarLog();
        assertEquals(usuario, log.getUsuario());
        assertEquals(8, log.getRegistroId());
        assertEquals("caixa", log.getNomeUsuario());
        assertEquals("Falha de autenticacao", log.getDescricao());
    }

    @Test
    void logoutEncerraASessaoDoHashEGravaLog() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        SessaoUsuario sessao = SessaoUsuario.builder().id(3).usuario(usuario).ativa(true).token("hash").build();
        when(contexto.ip()).thenReturn("203.0.113.10");
        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("token-de-teste")))
                .thenReturn(Optional.of(sessao));
        LocalDateTime antes = LocalDateTime.now(DateUtils.BR_ZONE);

        service.registrarLogout(usuario, "token-de-teste");

        assertEquals(Boolean.FALSE, sessao.getAtiva());
        assertFalse(sessao.getFim().isBefore(antes.minusSeconds(5)));
        verify(sessaoUsuarioRepository).save(sessao);
        LogSistema log = capturarLog();
        assertEquals(AcaoLog.LOGOUT, log.getAcao());
        assertEquals("usuario", log.getTabela());
        assertEquals(4, log.getRegistroId());
        assertEquals("Logout realizado", log.getDescricao());
        assertEquals("admin", log.getNomeUsuario());
    }

    @Test
    void logoutSemTokenOuSemSessaoAindaGravaOLog() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        when(contexto.ip()).thenReturn(null);
        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("ausente"))).thenReturn(Optional.empty());

        service.registrarLogout(usuario, "   ");
        service.registrarLogout(usuario, "ausente");

        verify(sessaoUsuarioRepository, never()).findFirstByToken(null);
        verify(sessaoUsuarioRepository).findFirstByToken(TokenHash.sha256("ausente"));
        verify(sessaoUsuarioRepository, never()).save(any());
        verify(logSistemaRepository, times(2)).save(any(LogSistema.class));
    }

    @Test
    void sessaoRevogadaDependeDoHashEDoEstadoAtivo() {
        assertFalse(service.sessaoRevogada(null));
        assertFalse(service.sessaoRevogada("  "));
        verify(sessaoUsuarioRepository, never()).findFirstByToken(any());

        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("ativa")))
                .thenReturn(Optional.of(SessaoUsuario.builder().ativa(true).build()));
        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("encerrada")))
                .thenReturn(Optional.of(SessaoUsuario.builder().ativa(false).build()));
        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("indefinida")))
                .thenReturn(Optional.of(SessaoUsuario.builder().ativa(null).build()));
        when(sessaoUsuarioRepository.findFirstByToken(TokenHash.sha256("ausente")))
                .thenReturn(Optional.empty());

        assertFalse(service.sessaoRevogada("ativa"));
        assertTrue(service.sessaoRevogada("encerrada"));
        assertTrue(service.sessaoRevogada("indefinida"));
        assertFalse(service.sessaoRevogada("ausente"));
    }

    @Test
    void buscarLogMapeiaRespostaSemExporUsuarioQuandoAusente() {
        LocalDateTime data = LocalDateTime.of(2026, 3, 15, 14, 30);
        when(logSistemaRepository.findById(5)).thenReturn(Optional.of(LogSistema.builder()
                .id(5)
                .acao(AcaoLog.DELETE)
                .tabela("mesa")
                .registroId(10)
                .descricao("Mesa removida")
                .ip("203.0.113.10")
                .nomeUsuario("admin")
                .valorAntigo("{\"nome\":\"A\"}")
                .data(data)
                .build()));

        LogSistemaResponse resposta = service.buscarLog(5);

        assertEquals(5, resposta.getId());
        assertNull(resposta.getUsuarioId());
        assertEquals("admin", resposta.getNomeUsuario());
        assertEquals("mesa", resposta.getTabela());
        assertEquals(AcaoLog.DELETE, resposta.getAcao());
        assertEquals(10, resposta.getRegistroId());
        assertEquals("Mesa removida", resposta.getDescricao());
        assertEquals("203.0.113.10", resposta.getIp());
        assertEquals("{\"nome\":\"A\"}", resposta.getValorAntigo());
        assertNull(resposta.getValorNovo());
        assertEquals(data, resposta.getData());
    }

    @Test
    void buscarLogInexistenteUsaOErroDoProjeto() {
        when(logSistemaRepository.findById(99)).thenReturn(Optional.empty());

        ResourceNotFoundException erro = assertThrows(ResourceNotFoundException.class, () -> service.buscarLog(99));

        assertEquals(ErrorEnum.AUDITORIA_NAO_ENCONTRADA, erro.getErrorEnum());
    }

    @Test
    void listagensMapeiamPaginaEAplicamOrdemPadraoQuandoNaoHaSort() {
        Usuario usuario = Usuario.builder().id(4).login("admin").build();
        LocalDateTime data = LocalDateTime.of(2026, 3, 15, 8, 12);
        when(logSistemaRepository.findAll(anySpecification(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(LogSistema.builder()
                        .id(1).usuario(usuario).nomeUsuario("admin").acao(AcaoLog.LOGIN).data(data).build())));
        when(loginHistoricoRepository.findAll(anyLoginSpecification(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(LoginHistorico.builder()
                        .id(2).usuario(usuario).ip("203.0.113.10").navegador("Mozilla/5.0").data(data).build())));
        when(sessaoUsuarioRepository.findAll(anySessaoSpecification(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(SessaoUsuario.builder()
                        .id(3).usuario(usuario).ip("203.0.113.10").inicio(data).ativa(true).build())));

        Page<LogSistemaResponse> logs = service.listarLogs(new LogSistemaFilter(), PageRequest.of(1, 10));
        Page<LoginHistoricoResponse> logins = service.listarLogins(null, PageRequest.of(0, 20));
        Page<SessaoUsuarioResponse> sessoes = service.listarSessoes(new SessaoUsuarioFilter(), PageRequest.of(0, 5));

        assertEquals(1, logs.getContent().getFirst().getId());
        assertEquals(4, logs.getContent().getFirst().getUsuarioId());
        assertEquals("admin", logins.getContent().getFirst().getLogin());
        assertEquals("Mozilla/5.0", logins.getContent().getFirst().getNavegador());
        assertEquals(Boolean.TRUE, sessoes.getContent().getFirst().getAtiva());
        assertNull(sessoes.getContent().getFirst().getFim());

        ArgumentCaptor<Pageable> logsPageable = ArgumentCaptor.forClass(Pageable.class);
        verify(logSistemaRepository).findAll(anySpecification(), logsPageable.capture());
        Sort.Order ordemLogs = logsPageable.getValue().getSort().getOrderFor("data");
        assertEquals(Sort.Direction.DESC, ordemLogs.getDirection());
        assertEquals(1, logsPageable.getValue().getPageNumber());
        assertEquals(10, logsPageable.getValue().getPageSize());

        ArgumentCaptor<Pageable> sessoesPageable = ArgumentCaptor.forClass(Pageable.class);
        verify(sessaoUsuarioRepository).findAll(anySessaoSpecification(), sessoesPageable.capture());
        assertEquals(Sort.Direction.DESC, sessoesPageable.getValue().getSort().getOrderFor("inicio").getDirection());
    }

    @Test
    void listagemPreservaOrdenacaoInformadaPeloCliente() {
        Pageable pageable = PageRequest.of(3, 15, Sort.by(Sort.Direction.ASC, "tabela"));
        when(logSistemaRepository.findAll(anySpecification(), eq(pageable))).thenReturn(Page.empty());

        assertTrue(service.listarLogs(null, pageable).isEmpty());

        verify(logSistemaRepository).findAll(anySpecification(), eq(pageable));
    }

    private LogSistema capturarLog() {
        ArgumentCaptor<LogSistema> captor = ArgumentCaptor.forClass(LogSistema.class);
        verify(logSistemaRepository).save(captor.capture());
        return captor.getValue();
    }

    @SuppressWarnings("unchecked")
    private static Specification<LogSistema> anySpecification() {
        return any(Specification.class);
    }

    @SuppressWarnings("unchecked")
    private static Specification<LoginHistorico> anyLoginSpecification() {
        return any(Specification.class);
    }

    @SuppressWarnings("unchecked")
    private static Specification<SessaoUsuario> anySessaoSpecification() {
        return any(Specification.class);
    }
}

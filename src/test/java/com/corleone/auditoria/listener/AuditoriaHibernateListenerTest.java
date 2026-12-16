package com.corleone.auditoria.listener;

import com.corleone.auditoria.entity.LoginHistorico;
import com.corleone.auditoria.entity.LogSistema;
import com.corleone.auditoria.entity.SessaoUsuario;
import com.corleone.auditoria.service.AuditoriaService;
import com.corleone.shared.enums.AcaoLog;
import com.corleone.usuario.entity.Usuario;
import jakarta.persistence.Table;
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuditoriaHibernateListenerTest {

    private final AuditoriaService auditoriaService = mock(AuditoriaService.class);
    private final AuditoriaHibernateListener listener = new AuditoriaHibernateListener(auditoriaService);

    @AfterEach
    void limparSincronizacao() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void naoExigeTratamentoPosCommitDoHibernate() {
        assertFalse(listener.requiresPostCommitHandling(mock(EntityPersister.class)));
    }

    @Test
    void insertUpdateEDeleteNaoAuditamAsPropriasTabelasDeAuditoria() {
        disparar(AcaoLog.INSERT, new LogSistema(), 1, new String[]{"descricao"}, null, new Object[]{"log"});
        disparar(AcaoLog.UPDATE, new LoginHistorico(), 2, new String[]{"ip"}, new Object[]{"a"}, new Object[]{"b"});
        disparar(AcaoLog.DELETE, new SessaoUsuario(), 3, new String[]{"ativa"}, new Object[]{true}, null);

        verifyNoInteractions(auditoriaService);
    }

    @Test
    void insertGravaNaHoraQuandoNaoHaTransacaoEOmiteDadosSensiveis() {
        Mesa mesa = new Mesa();

        disparar(AcaoLog.INSERT, mesa, 10L, nomesCompletos(), null, estadoCompleto());

        verify(auditoriaService).registrar(
                AcaoLog.INSERT,
                "mesa",
                10,
                "INSERT em mesa",
                null,
                "{\"nome\":\"Mesa \\\"1\\\"\",\"titulo\":\"ok\",\"vazio\":null}"
        );
    }

    @Test
    void updateEDeletePreservamSomenteOEstadoCorrespondente() {
        Mesa mesa = new Mesa();
        String[] nomes = {"titulo"};
        Object[] antigo = {"antes"};
        Object[] novo = {"depois"};

        disparar(AcaoLog.UPDATE, mesa, 4, nomes, antigo, novo);
        disparar(AcaoLog.DELETE, mesa, 4, nomes, antigo, null);

        verify(auditoriaService).registrar(AcaoLog.UPDATE, "mesa", 4, "UPDATE em mesa",
                "{\"titulo\":\"antes\"}", "{\"titulo\":\"depois\"}");
        verify(auditoriaService).registrar(AcaoLog.DELETE, "mesa", 4, "DELETE em mesa",
                "{\"titulo\":\"antes\"}", null);
    }

    @Test
    void somenteCamposSensiveisGeramJsonNuloEIdNaoNumericoNaoViraRegistro() {
        disparar(AcaoLog.INSERT, new Mesa(), "abc", new String[]{"senha", "token"}, null, new Object[]{"a", "b"});

        verify(auditoriaService).registrar(AcaoLog.INSERT, "mesa", null, "INSERT em mesa", null, null);
    }

    @Test
    void nomeDeTabelaEmBrancoUsaONomeDaClasse() {
        disparar(AcaoLog.INSERT, new SemNome(), 3, new String[]{"titulo"}, null, new Object[]{"x"});

        verify(auditoriaService).registrar(AcaoLog.INSERT, "SemNome", 3, "INSERT em SemNome", null, "{\"titulo\":\"x\"}");
    }

    @Test
    void classeSemTabelaUsaONomeSimples() {
        disparar(AcaoLog.INSERT, new SemTabela(), 3, new String[]{"titulo"}, null, new Object[]{"x"});

        verify(auditoriaService).registrar(AcaoLog.INSERT, "SemTabela", 3, "INSERT em SemTabela", null,
                "{\"titulo\":\"x\"}");
    }

    @Test
    void escapaBarraEAspasNaChaveENoValor() {
        disparar(AcaoLog.INSERT, new Mesa(), 1, new String[]{"a\\b\"c"}, null, new Object[]{"x\\y\"z"});

        verify(auditoriaService).registrar(AcaoLog.INSERT, "mesa", 1, "INSERT em mesa", null,
                "{\"a\\\\b\\\"c\":\"x\\\\y\\\"z\"}");
    }

    @Test
    void gravaSomenteDepoisDoCommit() {
        TransactionSynchronizationManager.initSynchronization();

        disparar(AcaoLog.INSERT, new Mesa(), 7, new String[]{"titulo"}, null, new Object[]{"depois"});
        verifyNoInteractions(auditoriaService);

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);

        verify(auditoriaService).registrar(AcaoLog.INSERT, "mesa", 7, "INSERT em mesa", null, "{\"titulo\":\"depois\"}");
    }

    @Test
    void rollbackNaoGravaAuditoria() {
        TransactionSynchronizationManager.initSynchronization();

        disparar(AcaoLog.DELETE, new Mesa(), 7, new String[]{"titulo"}, new Object[]{"antes"}, null);
        TransactionSynchronizationManager.clearSynchronization();

        verifyNoInteractions(auditoriaService);
    }

    private void disparar(AcaoLog acao, Object entidade, Object id, String[] nomes, Object[] antigo, Object[] novo) {
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(nomes);
        switch (acao) {
            case INSERT -> {
                PostInsertEvent evento = mock(PostInsertEvent.class);
                when(evento.getEntity()).thenReturn(entidade);
                when(evento.getId()).thenReturn(id);
                when(evento.getPersister()).thenReturn(persister);
                when(evento.getState()).thenReturn(novo);
                listener.onPostInsert(evento);
            }
            case UPDATE -> {
                PostUpdateEvent evento = mock(PostUpdateEvent.class);
                when(evento.getEntity()).thenReturn(entidade);
                when(evento.getId()).thenReturn(id);
                when(evento.getPersister()).thenReturn(persister);
                when(evento.getOldState()).thenReturn(antigo);
                when(evento.getState()).thenReturn(novo);
                listener.onPostUpdate(evento);
            }
            case DELETE -> {
                PostDeleteEvent evento = mock(PostDeleteEvent.class);
                when(evento.getEntity()).thenReturn(entidade);
                when(evento.getId()).thenReturn(id);
                when(evento.getPersister()).thenReturn(persister);
                when(evento.getDeletedState()).thenReturn(antigo);
                listener.onPostDelete(evento);
            }
            default -> throw new IllegalArgumentException(acao.name());
        }
    }

    private static String[] nomesCompletos() {
        return new String[]{
                "nome", "senha", "token", "password", "refreshToken", "itens", "opcoes", "dono", null, "titulo", "vazio"
        };
    }

    private static Object[] estadoCompleto() {
        return new Object[]{
                "Mesa \"1\"",
                "segredo",
                "tok",
                "pwd",
                "refresh",
                List.of("a"),
                new String[]{"b"},
                Usuario.builder().id(1).login("admin").build(),
                "ignorado",
                "ok",
                null
        };
    }

    @Table(name = "mesa")
    private static final class Mesa {
    }

    @Table(name = " ")
    private static final class SemNome {
    }

    private static final class SemTabela {
    }
}

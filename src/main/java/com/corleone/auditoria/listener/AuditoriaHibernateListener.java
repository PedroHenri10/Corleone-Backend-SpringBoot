package com.corleone.auditoria.listener;

import com.corleone.auditoria.entity.LoginHistorico;
import com.corleone.auditoria.entity.LogSistema;
import com.corleone.auditoria.entity.SessaoUsuario;
import com.corleone.auditoria.service.AuditoriaService;
import com.corleone.shared.enums.AcaoLog;
import jakarta.persistence.Table;
import lombok.RequiredArgsConstructor;
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostDeleteEventListener;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.event.spi.PostUpdateEventListener;
import org.hibernate.persister.entity.EntityPersister;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class AuditoriaHibernateListener implements PostInsertEventListener, PostUpdateEventListener,
        PostDeleteEventListener {

    private static final Set<String> CAMPOS_SENSIVEIS = Set.of("senha", "token", "password", "refreshToken");

    private final AuditoriaService auditoriaService;

    @Override
    public void onPostInsert(PostInsertEvent event) {
        enfileirar(AcaoLog.INSERT, event.getEntity(), event.getId(), event.getPersister().getPropertyNames(),
                null, event.getState());
    }

    @Override
    public void onPostUpdate(PostUpdateEvent event) {
        enfileirar(AcaoLog.UPDATE, event.getEntity(), event.getId(), event.getPersister().getPropertyNames(),
                event.getOldState(), event.getState());
    }

    @Override
    public void onPostDelete(PostDeleteEvent event) {
        enfileirar(AcaoLog.DELETE, event.getEntity(), event.getId(), event.getPersister().getPropertyNames(),
                event.getDeletedState(), null);
    }

    @Override
    public boolean requiresPostCommitHandling(EntityPersister persister) {
        return false;
    }

    private void enfileirar(
            AcaoLog acao,
            Object entidade,
            Object id,
            String[] nomes,
            Object[] estadoAntigo,
            Object[] estadoNovo
    ) {
        if (entidade instanceof LogSistema
                || entidade instanceof LoginHistorico
                || entidade instanceof SessaoUsuario) {
            return;
        }

        String tabela = nomeDaTabela(entidade);
        Integer registroId = paraInteger(id);
        String valorAntigo = paraJson(nomes, estadoAntigo);
        String valorNovo = paraJson(nomes, estadoNovo);
        String descricao = acao.name() + " em " + tabela;

        Runnable gravar = () -> auditoriaService.registrar(acao, tabela, registroId, descricao, valorAntigo, valorNovo);

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            gravar.run();
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                gravar.run();
            }
        });
    }

    private String nomeDaTabela(Object entidade) {
        Table tabela = entidade.getClass().getAnnotation(Table.class);
        if (tabela != null && !tabela.name().isBlank()) {
            return tabela.name();
        }
        return entidade.getClass().getSimpleName();
    }

    private Integer paraInteger(Object id) {
        if (id instanceof Integer valor) {
            return valor;
        }
        if (id instanceof Number numero) {
            return numero.intValue();
        }
        return null;
    }

    private String paraJson(String[] nomes, Object[] estado) {
        if (nomes == null || estado == null) {
            return null;
        }
        Map<String, String> valores = new LinkedHashMap<>();
        int limite = Math.min(nomes.length, estado.length);
        for (int indice = 0; indice < limite; indice++) {
            String nome = nomes[indice];
            if (nome == null || CAMPOS_SENSIVEIS.contains(nome)) {
                continue;
            }
            Object valor = estado[indice];
            if (valor instanceof Collection<?> || (valor != null && valor.getClass().isArray())) {
                continue;
            }
            if (valor != null && valor.getClass().getName().startsWith("com.corleone.")) {
                continue;
            }
            valores.put(nome, valor == null ? null : String.valueOf(valor));
        }
        if (valores.isEmpty()) {
            return null;
        }
        StringBuilder json = new StringBuilder("{");
        boolean primeiro = true;
        for (Map.Entry<String, String> entrada : valores.entrySet()) {
            if (!primeiro) {
                json.append(',');
            }
            primeiro = false;
            json.append('"').append(escapar(entrada.getKey())).append("\":");
            if (entrada.getValue() == null) {
                json.append("null");
            } else {
                json.append('"').append(escapar(entrada.getValue())).append('"');
            }
        }
        json.append('}');
        return json.toString();
    }

    private String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

package com.corleone.auditoria.service;

import com.corleone.auditoria.AuditoriaContexto;
import com.corleone.auditoria.entity.LoginHistorico;
import com.corleone.auditoria.entity.LogSistema;
import com.corleone.auditoria.repository.LoginHistoricoRepository;
import com.corleone.auditoria.repository.LogSistemaRepository;
import com.corleone.shared.enums.AcaoLog;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final LogSistemaRepository logSistemaRepository;
    private final LoginHistoricoRepository loginHistoricoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaContexto contexto;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(
            AcaoLog acao,
            String tabela,
            Integer registroId,
            String descricao,
            String valorAntigo,
            String valorNovo
    ) {
        gravar(acao, tabela, registroId, descricao, valorAntigo, valorNovo, contexto.usuarioAutenticado(), null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarLoginSucesso(Usuario usuario) {
        loginHistoricoRepository.save(LoginHistorico.builder()
                .usuario(usuario)
                .ip(contexto.ip())
                .navegador(contexto.navegador())
                .build());
        gravar(AcaoLog.LOGIN, "usuario", usuario.getId(), "Login realizado", null, null, usuario, usuario.getLogin());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarLoginFalha(String loginInformado) {
        Usuario usuario = loginInformado == null || loginInformado.isBlank()
                ? null
                : usuarioRepository.findByLogin(loginInformado).orElse(null);
        gravar(
                AcaoLog.LOGIN,
                "usuario",
                usuario == null ? null : usuario.getId(),
                "Falha de autenticacao",
                null,
                null,
                usuario,
                loginInformado
        );
    }

    private void gravar(
            AcaoLog acao,
            String tabela,
            Integer registroId,
            String descricao,
            String valorAntigo,
            String valorNovo,
            Usuario usuario,
            String nomeUsuario
    ) {
        String nome = nomeUsuario;
        if (nome == null && usuario != null) {
            nome = usuario.getLogin();
        }
        logSistemaRepository.save(LogSistema.builder()
                .usuario(usuario)
                .tabela(tabela)
                .acao(acao)
                .registroId(registroId)
                .descricao(descricao)
                .ip(contexto.ip())
                .nomeUsuario(nome)
                .valorAntigo(valorAntigo)
                .valorNovo(valorNovo)
                .build());
    }
}

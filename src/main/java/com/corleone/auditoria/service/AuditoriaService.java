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
import com.corleone.auditoria.specification.LogSistemaSpecification;
import com.corleone.auditoria.specification.LoginHistoricoSpecification;
import com.corleone.auditoria.specification.SessaoUsuarioSpecification;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.shared.enums.AcaoLog;
import com.corleone.shared.util.DateUtils;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final LogSistemaRepository logSistemaRepository;
    private final LoginHistoricoRepository loginHistoricoRepository;
    private final SessaoUsuarioRepository sessaoUsuarioRepository;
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
    public void registrarLoginSucesso(Usuario usuario, String accessToken) {
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        loginHistoricoRepository.save(LoginHistorico.builder()
                .usuario(usuario)
                .ip(contexto.ip())
                .navegador(contexto.navegador())
                .build());

        sessaoUsuarioRepository.save(SessaoUsuario.builder()
                .usuario(usuario)
                .token(TokenHash.sha256(accessToken))
                .ip(contexto.ip())
                .inicio(agora)
                .ativa(true)
                .build());

        usuario.setUltimoAcesso(agora);
        usuarioRepository.save(usuario);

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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarLogout(Usuario usuario, String accessToken) {
        String hash = TokenHash.sha256(accessToken);
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        if (hash != null) {
            sessaoUsuarioRepository.findFirstByToken(hash).ifPresent(sessao -> {
                sessao.setAtiva(false);
                sessao.setFim(agora);
                sessaoUsuarioRepository.save(sessao);
            });
        }

        gravar(AcaoLog.LOGOUT, "usuario", usuario.getId(), "Logout realizado", null, null, usuario, usuario.getLogin());
    }

    public boolean sessaoRevogada(String accessToken) {
        String hash = TokenHash.sha256(accessToken);
        if (hash == null) {
            return false;
        }
        return sessaoUsuarioRepository.findFirstByToken(hash)
                .map(sessao -> !Boolean.TRUE.equals(sessao.getAtiva()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public LogSistemaResponse buscarLog(Integer id) {
        return toLogResponse(logSistemaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.AUDITORIA_NAO_ENCONTRADA)));
    }

    @Transactional(readOnly = true)
    public Page<LogSistemaResponse> listarLogs(LogSistemaFilter filtro, Pageable pageable) {
        return logSistemaRepository.findAll(LogSistemaSpecification.filtrar(filtro), ordenar(pageable, "data"))
                .map(this::toLogResponse);
    }

    @Transactional(readOnly = true)
    public Page<LoginHistoricoResponse> listarLogins(LoginHistoricoFilter filtro, Pageable pageable) {
        return loginHistoricoRepository.findAll(LoginHistoricoSpecification.filtrar(filtro), ordenar(pageable, "data"))
                .map(this::toLoginResponse);
    }

    @Transactional(readOnly = true)
    public Page<SessaoUsuarioResponse> listarSessoes(SessaoUsuarioFilter filtro, Pageable pageable) {
        return sessaoUsuarioRepository.findAll(SessaoUsuarioSpecification.filtrar(filtro), ordenar(pageable, "inicio"))
                .map(this::toSessaoResponse);
    }

    private Pageable ordenar(Pageable pageable, String propriedade) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, propriedade));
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

    private LogSistemaResponse toLogResponse(LogSistema log) {
        return LogSistemaResponse.builder()
                .id(log.getId())
                .usuarioId(log.getUsuario() == null ? null : log.getUsuario().getId())
                .nomeUsuario(log.getNomeUsuario())
                .tabela(log.getTabela())
                .acao(log.getAcao())
                .registroId(log.getRegistroId())
                .descricao(log.getDescricao())
                .ip(log.getIp())
                .valorAntigo(log.getValorAntigo())
                .valorNovo(log.getValorNovo())
                .data(log.getData())
                .build();
    }

    private LoginHistoricoResponse toLoginResponse(LoginHistorico historico) {
        return LoginHistoricoResponse.builder()
                .id(historico.getId())
                .usuarioId(historico.getUsuario().getId())
                .login(historico.getUsuario().getLogin())
                .ip(historico.getIp())
                .navegador(historico.getNavegador())
                .data(historico.getData())
                .build();
    }

    private SessaoUsuarioResponse toSessaoResponse(SessaoUsuario sessao) {
        return SessaoUsuarioResponse.builder()
                .id(sessao.getId())
                .usuarioId(sessao.getUsuario().getId())
                .login(sessao.getUsuario().getLogin())
                .ip(sessao.getIp())
                .inicio(sessao.getInicio())
                .fim(sessao.getFim())
                .ativa(sessao.getAtiva())
                .build();
    }
}

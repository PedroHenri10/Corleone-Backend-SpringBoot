package com.corleone.usuario.service;

import com.corleone.exception.BusinessException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.shared.util.DateUtils;
import com.corleone.usuario.dto.UsuarioFilter;
import com.corleone.usuario.dto.UsuarioRequest;
import com.corleone.usuario.dto.UsuarioResponse;
import com.corleone.usuario.dto.UsuarioResumoResponse;
import com.corleone.usuario.entity.Role;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.entity.UsuarioRole;
import com.corleone.usuario.mapper.UsuarioMapper;
import com.corleone.usuario.repository.UsuarioRepository;
import com.corleone.usuario.repository.UsuarioRoleRepository;
import com.corleone.usuario.specification.UsuarioSpecification;
import com.corleone.usuario.validator.UsuarioValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private static final int MYSQL_CHAVE_DUPLICADA = 1062;
    private static final Pattern CHAVE_LOGIN = Pattern.compile(" for key '(?:usuario\\.)?usu_login'\\z");

    private final UsuarioRepository usuarioRepository;
    private final UsuarioRoleRepository usuarioRoleRepository;
    private final UsuarioMapper mapper;
    private final UsuarioValidator validator;
    private final PasswordEncoder passwordEncoder;

    public UsuarioResponse criar(UsuarioRequest request) {
        String login = request.getLogin().trim();
        validator.validarLoginCadastro(login);

        Funcionario funcionario = validator.validarFuncionarioAtivo(request.getFuncionarioId());
        List<Role> roles = validator.validarRoles(request.getRoles());

        Usuario usuario = mapper.toEntity(request, funcionario);
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);

        usuario.setLogin(login);
        usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        usuario.setAtivo(true);
        if (usuario.getTrocarSenha() == null) {
            usuario.setTrocarSenha(false);
        }
        usuario.setDataCriacao(agora);

        try {
            usuario = usuarioRepository.saveAndFlush(usuario);
            usuario.setRoles(salvarRoles(usuario, roles, agora));
        } catch (DataIntegrityViolationException falha) {
            throw traduzirConflitoLogin(falha);
        }

        return mapper.toResponse(usuario);
    }

    public UsuarioResponse atualizar(Integer id, UsuarioRequest request) {
        Usuario usuario = validator.validarUsuario(id);

        String login = request.getLogin().trim();
        validator.validarLoginAtualizacao(id, login);

        Funcionario funcionario = validator.validarFuncionarioAtivo(request.getFuncionarioId());
        List<Role> roles = request.getRoles() == null ? null : validator.validarRoles(request.getRoles());

        mapper.updateEntity(usuario, request, funcionario);
        usuario.setLogin(login);
        if (request.getSenha() != null && !request.getSenha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(request.getSenha()));
        }
        LocalDateTime agora = LocalDateTime.now(DateUtils.BR_ZONE);
        usuario.setDataAtualizacao(agora);

        try {
            if (roles != null) {
                usuarioRoleRepository.deleteByUsuario(usuario);
                usuarioRoleRepository.flush();
                usuario.setRoles(salvarRoles(usuario, roles, agora));
            }
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException falha) {
            throw traduzirConflitoLogin(falha);
        }

        return mapper.toResponse(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Integer id) {
        return mapper.toResponse(validator.validarUsuario(id));
    }

    @Transactional(readOnly = true)
    public Page<UsuarioResumoResponse> listar(UsuarioFilter filtro, Pageable pageable) {
        return usuarioRepository.findAll(UsuarioSpecification.filtrar(filtro), pageable)
                .map(mapper::toResumoResponse);
    }

    public void desativar(Integer id) {
        Usuario usuario = validator.validarUsuario(id);

        if (Boolean.FALSE.equals(usuario.getAtivo())) {
            throw new BusinessException(ErrorEnum.USUARIO_INATIVO);
        }

        usuario.setAtivo(false);
        usuario.setDataAtualizacao(LocalDateTime.now(DateUtils.BR_ZONE));
        usuarioRepository.save(usuario);
    }

    private List<UsuarioRole> salvarRoles(Usuario usuario, List<Role> roles, LocalDateTime agora) {
        List<UsuarioRole> usuarioRoles = roles.stream()
                .map(role -> UsuarioRole.builder()
                        .usuario(usuario)
                        .role(role)
                        .dataCriacao(agora)
                        .build())
                .toList();
        return usuarioRoleRepository.saveAll(usuarioRoles);
    }

    private RuntimeException traduzirConflitoLogin(DataIntegrityViolationException falha) {
        for (Throwable causa = falha.getCause(); causa != null; causa = causa.getCause()) {
            if (causa instanceof SQLException sql) {
                for (SQLException erro = sql; erro != null; erro = erro.getNextException()) {
                    if (erro.getErrorCode() == MYSQL_CHAVE_DUPLICADA
                            && erro.getMessage() != null && CHAVE_LOGIN.matcher(erro.getMessage()).find()) {
                        BusinessException conflito = new BusinessException(ErrorEnum.LOGIN_JA_CADASTRADO);
                        conflito.initCause(falha);
                        return conflito;
                    }
                }
            }
        }
        return falha;
    }
}

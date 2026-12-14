package com.corleone.usuario.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.usuario.entity.Role;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.RoleRepository;
import com.corleone.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UsuarioValidator {

    private final UsuarioRepository usuarioRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final RoleRepository roleRepository;

    public Usuario validarUsuario(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.USUARIO_NAO_ENCONTRADO));
    }

    public Funcionario validarFuncionario(Integer id) {
        return funcionarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.FUNCIONARIO_NAO_ENCONTRADO));
    }

    public Funcionario validarFuncionarioAtivo(Integer id) {
        Funcionario funcionario = validarFuncionario(id);
        if (!Boolean.TRUE.equals(funcionario.getFunAtivo())) {
            throw new BusinessException(ErrorEnum.FUNCIONARIO_INATIVO);
        }
        return funcionario;
    }

    public void validarLoginCadastro(String login) {
        if (usuarioRepository.existsByLoginIgnoreCase(login)) {
            throw new BusinessException(ErrorEnum.LOGIN_JA_CADASTRADO);
        }
    }

    public void validarLoginAtualizacao(Integer id, String login) {
        if (usuarioRepository.existsByLoginIgnoreCaseAndIdNot(login, id)) {
            throw new BusinessException(ErrorEnum.LOGIN_JA_CADASTRADO);
        }
    }

    public List<Role> validarRoles(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        Set<Integer> unicos = new LinkedHashSet<>();
        for (Integer id : ids) {
            if (id == null || id <= 0 || !unicos.add(id)) {
                throw new BusinessException(ErrorEnum.REQUEST_INVALIDO);
            }
        }

        List<Role> roles = roleRepository.findByIdIn(new ArrayList<>(unicos));
        if (roles.size() != unicos.size()) {
            throw new ResourceNotFoundException(ErrorEnum.ROLE_NAO_ENCONTRADA);
        }
        for (Role role : roles) {
            if (!Boolean.TRUE.equals(role.getAtivo())) {
                throw new BusinessException(ErrorEnum.ROLE_INATIVA);
            }
        }
        return roles;
    }
}

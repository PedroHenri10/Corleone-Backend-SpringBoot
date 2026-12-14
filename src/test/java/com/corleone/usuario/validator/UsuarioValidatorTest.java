package com.corleone.usuario.validator;

import com.corleone.exception.BusinessException;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.funcionario.entity.Funcionario;
import com.corleone.funcionario.repository.FuncionarioRepository;
import com.corleone.usuario.entity.Role;
import com.corleone.usuario.repository.RoleRepository;
import com.corleone.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioValidatorTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock FuncionarioRepository funcionarioRepository;
    @Mock RoleRepository roleRepository;
    @InjectMocks UsuarioValidator validator;

    @Test
    void loginDuplicadoNoCadastro() {
        when(usuarioRepository.existsByLoginIgnoreCase("ana")).thenReturn(true);

        BusinessException erro = assertThrows(BusinessException.class, () -> validator.validarLoginCadastro("ana"));

        assertEquals(ErrorEnum.LOGIN_JA_CADASTRADO, erro.getErrorEnum());
    }

    @Test
    void funcionarioInativoNaoPodeReceberUsuario() {
        when(funcionarioRepository.findById(1))
                .thenReturn(Optional.of(Funcionario.builder().funId(1).funAtivo(false).build()));

        BusinessException erro = assertThrows(BusinessException.class, () -> validator.validarFuncionarioAtivo(1));

        assertEquals(ErrorEnum.FUNCIONARIO_INATIVO, erro.getErrorEnum());
    }

    @Test
    void listaNulaDePapeisNaoFalha() {
        assertTrue(validator.validarRoles(null).isEmpty());
        verifyNoInteractions(roleRepository);
    }

    @Test
    void papeisRepetidosSaoInvalidos() {
        BusinessException erro = assertThrows(BusinessException.class, () -> validator.validarRoles(List.of(1, 1)));

        assertEquals(ErrorEnum.REQUEST_INVALIDO, erro.getErrorEnum());
        verifyNoInteractions(roleRepository);
    }

    @Test
    void papelInexistente() {
        when(roleRepository.findByIdIn(List.of(1, 2))).thenReturn(List.of(role(1, true)));

        ResourceNotFoundException erro = assertThrows(ResourceNotFoundException.class,
                () -> validator.validarRoles(List.of(1, 2)));

        assertEquals(ErrorEnum.ROLE_NAO_ENCONTRADA, erro.getErrorEnum());
    }

    @Test
    void papelInativo() {
        when(roleRepository.findByIdIn(List.of(1))).thenReturn(List.of(role(1, false)));

        BusinessException erro = assertThrows(BusinessException.class, () -> validator.validarRoles(List.of(1)));

        assertEquals(ErrorEnum.ROLE_INATIVA, erro.getErrorEnum());
    }

    private Role role(int id, boolean ativo) {
        return Role.builder().id(id).ativo(ativo).nome("ROLE_" + id).build();
    }
}

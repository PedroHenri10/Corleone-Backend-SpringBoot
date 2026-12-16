package com.corleone.security;

import com.corleone.auditoria.service.AuditoriaService;
import com.corleone.auth.dto.LoginRequest;
import com.corleone.auth.dto.LoginResponse;
import com.corleone.exception.CredenciaisInvalidasException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuditoriaService auditoriaService;
    @InjectMocks AuthenticationService service;

    @Test
    void loginDeUsuarioInexistenteRegistraFalhaENaoEmiteToken() {
        LoginRequest request = pedido("fantasma", "segredo");
        when(usuarioRepository.findByLoginAndAtivoTrue("fantasma")).thenReturn(Optional.empty());

        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> service.login(request));

        assertEquals(ErrorEnum.CREDENCIAIS_INVALIDAS, erro.getErrorEnum());
        verify(auditoriaService).registrarLoginFalha("fantasma");
        verify(passwordEncoder, never()).matches(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        verify(jwtService, never()).generateAccessToken(org.mockito.ArgumentMatchers.any());
        verify(auditoriaService, never()).registrarLoginSucesso(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void senhaIncorretaRegistraFalhaENaoEmiteToken() {
        Usuario usuario = usuario("admin", "hash-da-senha");
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("errada", "hash-da-senha")).thenReturn(false);

        CredenciaisInvalidasException erro = assertThrows(CredenciaisInvalidasException.class,
                () -> service.login(pedido("admin", "errada")));

        assertEquals(ErrorEnum.CREDENCIAIS_INVALIDAS, erro.getErrorEnum());
        verify(auditoriaService).registrarLoginFalha("admin");
        verify(jwtService, never()).generateAccessToken(org.mockito.ArgumentMatchers.any());
        verify(auditoriaService, never()).registrarLoginSucesso(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void loginValidoDevolveOsDoisTokensEAuditaSomenteODeAcesso() {
        Usuario usuario = usuario("admin", "hash-da-senha");
        when(usuarioRepository.findByLoginAndAtivoTrue("admin")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("segredo", "hash-da-senha")).thenReturn(true);
        when(jwtService.generateAccessToken("admin")).thenReturn("access-de-teste");
        when(jwtService.generateRefreshToken("admin")).thenReturn("refresh-de-teste");

        LoginResponse resposta = service.login(pedido("admin", "segredo"));

        assertEquals("access-de-teste", resposta.getToken());
        assertEquals("refresh-de-teste", resposta.getRefreshToken());
        assertNotEquals(resposta.getToken(), resposta.getRefreshToken());
        verify(auditoriaService).registrarLoginSucesso(usuario, "access-de-teste");
        verify(auditoriaService, never()).registrarLoginFalha(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void logoutEncaminhaUsuarioETokenAoRegistro() {
        Usuario usuario = usuario("admin", "hash-da-senha");

        service.logout(usuario, "access-de-teste");

        verify(auditoriaService).registrarLogout(usuario, "access-de-teste");
    }

    private static LoginRequest pedido(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    private static Usuario usuario(String login, String senha) {
        return Usuario.builder().id(4).login(login).senha(senha).ativo(true).build();
    }
}

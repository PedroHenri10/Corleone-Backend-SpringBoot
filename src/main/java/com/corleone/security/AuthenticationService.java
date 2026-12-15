package com.corleone.security;

import com.corleone.auditoria.service.AuditoriaService;
import com.corleone.auth.dto.LoginRequest;
import com.corleone.auth.dto.LoginResponse;
import com.corleone.exception.CredenciaisInvalidasException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    public AuthenticationService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuditoriaService auditoriaService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditoriaService = auditoriaService;
    }

    public LoginResponse login(LoginRequest request) {

        Usuario usuario = usuarioRepository
                .findByLoginAndAtivoTrue(request.getUsername())
                .orElse(null);

        if (usuario == null) {
            auditoriaService.registrarLoginFalha(request.getUsername());
            throw new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS);
        }

        boolean senhaValida = passwordEncoder.matches(
                request.getPassword(),
                usuario.getSenha()
        );

        if (!senhaValida) {
            auditoriaService.registrarLoginFalha(request.getUsername());
            throw new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS);
        }

        String token = jwtService.generateAccessToken(usuario.getLogin());
        String refreshToken = jwtService.generateRefreshToken(usuario.getLogin());

        auditoriaService.registrarLoginSucesso(usuario, token);

        return LoginResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .build();
    }

    public void logout(Usuario usuario, String accessToken) {
        auditoriaService.registrarLogout(usuario, accessToken);
    }

}
package com.corleone.auth;

import com.corleone.auth.docs.AuthApi;
import com.corleone.exception.ResourceNotFoundException;
import com.corleone.exceptionhandler.ErrorEnum;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import com.corleone.auth.dto.*;
import com.corleone.exception.CredenciaisInvalidasException;
import com.corleone.security.AuthenticationService;
import com.corleone.security.JwtService;
import com.corleone.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController implements AuthApi {

    private final AuthenticationService authenticationService;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthenticationService authenticationService, JwtService jwtService, UsuarioRepository usuarioRepository){
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authenticationService.login(request);

        return ResponseEntity.ok(
                ApiResponse.<LoginResponse>builder()
                        .success(true)
                        .message("Login realizado com sucesso")
                        .data(response)
                        .build()
        );
    }

    @Override
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MeResponse>> me(@AuthenticationPrincipal UserDetails user
    ) {

        if (user == null) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(
                            ApiResponse.<MeResponse>builder()
                                    .success(false)
                                    .message("Usuário não autenticado")
                                    .build()
                    );
        }

        Usuario usuario = usuarioRepository
                        .findByLoginAndAtivoTrue(user.getUsername())
                        .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.USUARIO_NAO_ENCONTRADO));

        MeResponse response =
                MeResponse.builder()
                        .id(usuario.getId())
                        .login(usuario.getLogin())
                        .build();

        return ResponseEntity.ok(
                ApiResponse.<MeResponse>builder()
                        .success(true)
                        .message("Usuário autenticado")
                        .data(response)
                        .build()
        );
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshTokenResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        if (!jwtService.isRefreshTokenValid(request.getToken())) {
            throw new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS);
        }

        String username;
        try {
            username = jwtService.extractUsername(request.getToken());
        } catch (JWTVerificationException exception) {
            throw new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS);
        }

        usuarioRepository.findByLoginAndAtivoTrue(username)
                .orElseThrow(() -> new CredenciaisInvalidasException(ErrorEnum.CREDENCIAIS_INVALIDAS));

        String novoToken = jwtService.generateAccessToken(username);

        return ResponseEntity.ok(ApiResponse.<RefreshTokenResponse>builder()
                        .success(true)
                        .message("Token renovado com sucesso")
                        .data(RefreshTokenResponse
                                        .builder()
                                        .token(novoToken)
                                        .build())
                        .build()
        );
    }

    @Override
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @AuthenticationPrincipal UserDetails user,
            HttpServletRequest request
    ) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Usuario usuario = usuarioRepository
                .findByLoginAndAtivoTrue(user.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorEnum.USUARIO_NAO_ENCONTRADO));

        authenticationService.logout(usuario, extrairBearer(request));
        return ResponseEntity.noContent().build();
    }

    private String extrairBearer(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7);
    }
}

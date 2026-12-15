package com.corleone.auditoria;

import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class AuditoriaContexto {

    private static final int TAMANHO_MAXIMO_NAVEGADOR = 255;

    private final UsuarioRepository usuarioRepository;

    public Usuario usuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return usuarioRepository.findByLogin(authentication.getName()).orElse(null);
    }

    public String ip() {
        ServletRequestAttributes atributos = atributosDaRequisicao();
        if (atributos == null) {
            return null;
        }
        return atributos.getRequest().getRemoteAddr();
    }

    public String navegador() {
        ServletRequestAttributes atributos = atributosDaRequisicao();
        if (atributos == null) {
            return null;
        }
        String userAgent = atributos.getRequest().getHeader("User-Agent");
        if (userAgent == null || userAgent.isBlank()) {
            return null;
        }
        return userAgent.length() <= TAMANHO_MAXIMO_NAVEGADOR
                ? userAgent
                : userAgent.substring(0, TAMANHO_MAXIMO_NAVEGADOR);
    }

    private ServletRequestAttributes atributosDaRequisicao() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos)) {
            return null;
        }
        return atributos;
    }
}

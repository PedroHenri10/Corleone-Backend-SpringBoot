package com.corleone.usuario.specification;

import com.corleone.usuario.dto.UsuarioFilter;
import com.corleone.usuario.entity.Usuario;
import org.springframework.data.jpa.domain.Specification;

public final class UsuarioSpecification {

    private UsuarioSpecification() {
    }

    public static Specification<Usuario> filtrar(UsuarioFilter filtro) {
        if (filtro == null) {
            return ativo(null);
        }
        return ativo(filtro.getAtivo());
    }

    public static Specification<Usuario> ativo(Boolean ativo) {
        return (root, query, cb) -> Boolean.FALSE.equals(ativo)
                ? cb.isFalse(root.get("ativo"))
                : cb.isTrue(root.get("ativo"));
    }
}

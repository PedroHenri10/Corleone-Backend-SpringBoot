package com.corleone.security;

import com.corleone.usuario.entity.RolePermissao;
import com.corleone.usuario.entity.Usuario;
import com.corleone.usuario.entity.UsuarioRole;
import com.corleone.usuario.repository.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    public UserDetailsServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByLoginAndAtivoTrue(username).
                orElseThrow(() -> new UsernameNotFoundException(
                        "Usuário não encontrado")
                );

        Set<GrantedAuthority> authorities = new HashSet<>();

        for (UsuarioRole usuarioRole : usuario.getRoles()) {
            if (!Boolean.TRUE.equals(usuarioRole.getRole().getAtivo())) {
                continue;
            }
            authorities.add(new SimpleGrantedAuthority(usuarioRole.getRole().getNome()));

            for (RolePermissao permissao: usuarioRole.getRole().getPermissoes())
            {
                if (Boolean.TRUE.equals(permissao.getPermissao().getAtivo())) {
                    authorities.add(new SimpleGrantedAuthority(permissao.getPermissao().getNome()));
                }
            }
        }

        return
                User.builder().username(usuario.getLogin()).password(usuario.getSenha()).authorities(authorities)
                        .disabled(!usuario.getAtivo()).build();
    }
}

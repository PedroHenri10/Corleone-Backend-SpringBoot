package com.corleone.auditoria.repository;

import com.corleone.auditoria.entity.SessaoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SessaoUsuarioRepository extends JpaRepository<SessaoUsuario, Integer>,
        JpaSpecificationExecutor<SessaoUsuario> {

    Optional<SessaoUsuario> findFirstByToken(String token);

    List<SessaoUsuario> findByUsuarioIdAndAtivaTrue(Integer usuarioId);
}

package com.corleone.usuario.repository;

import com.corleone.usuario.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>, JpaSpecificationExecutor<Usuario> {

    @Override
    @EntityGraph(attributePaths = "funcionario")
    Page<Usuario> findAll(Specification<Usuario> spec, Pageable pageable);

    Optional<Usuario> findByLoginAndAtivoTrue(String login);

    Optional<Usuario> findByLogin(String login);

    boolean existsByLoginIgnoreCase(String login);

    boolean existsByLoginIgnoreCaseAndIdNot(String login, Integer id);
}

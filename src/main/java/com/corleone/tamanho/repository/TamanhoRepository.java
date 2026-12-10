package com.corleone.tamanho.repository;

import com.corleone.tamanho.entity.Tamanho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface TamanhoRepository extends JpaRepository<Tamanho, Integer>, JpaSpecificationExecutor<Tamanho> {

    Optional<Tamanho> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Integer id);

}
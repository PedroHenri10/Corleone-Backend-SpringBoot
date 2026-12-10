package com.corleone.estoque.repository;

import com.corleone.estoque.entity.EstoqueAtual;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EstoqueAtualRepository extends JpaRepository<EstoqueAtual, Integer> {

    Optional<EstoqueAtual> findByProdutoId(Integer produtoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select estoque from EstoqueAtual estoque where estoque.produto.id = :produtoId")
    Optional<EstoqueAtual> findByProdutoIdForUpdate(@Param("produtoId") Integer produtoId);
}

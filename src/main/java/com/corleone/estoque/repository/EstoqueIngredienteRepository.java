package com.corleone.estoque.repository;

import com.corleone.estoque.entity.EstoqueIngrediente;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EstoqueIngredienteRepository extends JpaRepository<EstoqueIngrediente, Integer> {

    Optional<EstoqueIngrediente> findByIngredienteId(Integer ingredienteId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select estoque from EstoqueIngrediente estoque where estoque.ingrediente.id = :ingredienteId")
    Optional<EstoqueIngrediente> findByIngredienteIdForUpdate(@Param("ingredienteId") Integer ingredienteId);
}

package com.corleone.mesa.repository;

import com.corleone.mesa.entity.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MesaRepository extends JpaRepository<Mesa, Integer>, JpaSpecificationExecutor<Mesa> {

    boolean existsByNumero(Integer numero);

    boolean existsByNumeroAndIdNot(Integer numero, Integer id);
}

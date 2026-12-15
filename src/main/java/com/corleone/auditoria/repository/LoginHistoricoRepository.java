package com.corleone.auditoria.repository;

import com.corleone.auditoria.entity.LoginHistorico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface LoginHistoricoRepository extends JpaRepository<LoginHistorico, Integer>,
        JpaSpecificationExecutor<LoginHistorico> {
}

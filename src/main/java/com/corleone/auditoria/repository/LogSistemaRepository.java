package com.corleone.auditoria.repository;

import com.corleone.auditoria.entity.LogSistema;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogSistemaRepository extends JpaRepository<LogSistema, Integer> {
}

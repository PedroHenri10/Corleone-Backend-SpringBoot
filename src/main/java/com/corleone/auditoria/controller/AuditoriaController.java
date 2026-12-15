package com.corleone.auditoria.controller;

import com.corleone.auditoria.docs.AuditoriaApi;
import com.corleone.auditoria.dto.LogSistemaFilter;
import com.corleone.auditoria.dto.LogSistemaResponse;
import com.corleone.auditoria.dto.LoginHistoricoFilter;
import com.corleone.auditoria.dto.LoginHistoricoResponse;
import com.corleone.auditoria.dto.SessaoUsuarioFilter;
import com.corleone.auditoria.dto.SessaoUsuarioResponse;
import com.corleone.auditoria.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/api/auditoria")
@RequiredArgsConstructor
public class AuditoriaController implements AuditoriaApi {

    private final AuditoriaService service;

    @Override
    @GetMapping("/logs/{id}")
    @PreAuthorize("hasAuthority('AUDITORIA_VISUALIZAR')")
    public ResponseEntity<LogSistemaResponse> buscarLog(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarLog(id));
    }

    @Override
    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('AUDITORIA_VISUALIZAR')")
    public ResponseEntity<Page<LogSistemaResponse>> listarLogs(
            @ParameterObject LogSistemaFilter filtro,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarLogs(filtro, pageable));
    }

    @Override
    @GetMapping("/logins")
    @PreAuthorize("hasAuthority('AUDITORIA_VISUALIZAR')")
    public ResponseEntity<Page<LoginHistoricoResponse>> listarLogins(
            @ParameterObject LoginHistoricoFilter filtro,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarLogins(filtro, pageable));
    }

    @Override
    @GetMapping("/sessoes")
    @PreAuthorize("hasAuthority('AUDITORIA_VISUALIZAR')")
    public ResponseEntity<Page<SessaoUsuarioResponse>> listarSessoes(
            @ParameterObject SessaoUsuarioFilter filtro,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarSessoes(filtro, pageable));
    }
}

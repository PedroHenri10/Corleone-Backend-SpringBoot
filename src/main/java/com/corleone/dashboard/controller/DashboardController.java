package com.corleone.dashboard.controller;

import com.corleone.dashboard.docs.DashboardApi;
import com.corleone.dashboard.dto.DashboardAdministrativoResponse;
import com.corleone.dashboard.dto.DashboardOperacionalResponse;
import com.corleone.dashboard.dto.DashboardPeriodoFilter;
import com.corleone.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/api/dashboard")
@RequiredArgsConstructor
public class DashboardController implements DashboardApi {

    private final DashboardService service;

    @Override
    @GetMapping("/administrativo")
    @PreAuthorize("hasAuthority('DASHBOARD_VISUALIZAR')")
    public ResponseEntity<DashboardAdministrativoResponse> administrativo(@ParameterObject DashboardPeriodoFilter filtro) {
        return ResponseEntity.ok(service.administrativo(filtro));
    }

    @Override
    @GetMapping("/operacional")
    @PreAuthorize("hasAuthority('DASHBOARD_VISUALIZAR')")
    public ResponseEntity<DashboardOperacionalResponse> operacional() {
        return ResponseEntity.ok(service.operacional());
    }
}

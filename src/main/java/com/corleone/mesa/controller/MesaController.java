package com.corleone.mesa.controller;

import com.corleone.mesa.docs.MesaApi;
import com.corleone.mesa.dto.MesaFilter;
import com.corleone.mesa.dto.MesaRequest;
import com.corleone.mesa.dto.MesaResponse;
import com.corleone.mesa.dto.MesaResumoResponse;
import com.corleone.mesa.service.MesaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/mesas")
@RequiredArgsConstructor
public class MesaController implements MesaApi {

    private final MesaService mesaService;

    @Override
    @PostMapping
    @PreAuthorize("hasAuthority('MESA_CRIAR')")
    public ResponseEntity<MesaResponse> criar(@Valid @RequestBody MesaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mesaService.criar(request));
    }

    @Override
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('MESA_VISUALIZAR')")
    public ResponseEntity<MesaResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(mesaService.buscarPorId(id));
    }

    @Override
    @GetMapping
    @PreAuthorize("hasAuthority('MESA_VISUALIZAR')")
    public ResponseEntity<Page<MesaResumoResponse>> listar(@ParameterObject MesaFilter filtro,
                                                           @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(mesaService.listar(filtro, pageable));
    }

    @Override
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MESA_EDITAR')")
    public ResponseEntity<MesaResponse> atualizar(@PathVariable Integer id, @Valid @RequestBody MesaRequest request) {
        return ResponseEntity.ok(mesaService.atualizar(id, request));
    }

    @Override
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('MESA_EXCLUIR')")
    public ResponseEntity<Void> desativar(@PathVariable Integer id) {
        mesaService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PreAuthorize("hasAuthority('MESA_ABRIR')")
    @PatchMapping("/{id}/abrir")
    public ResponseEntity<MesaResponse> abrirMesa(@PathVariable Integer id) {
        return ResponseEntity.ok(mesaService.abrirMesa(id));
    }

    @Override
    @PreAuthorize("hasAuthority('MESA_FECHAR')")
    @PatchMapping("/{id}/fechar")
    public ResponseEntity<MesaResponse> fecharMesa(@PathVariable Integer id) {
        return ResponseEntity.ok(mesaService.fecharMesa(id));
    }

    @Override
    @PreAuthorize("hasAuthority('MESA_RESERVAR')")
    @PatchMapping("/{id}/reservar")
    public ResponseEntity<MesaResponse> reservarMesa(@PathVariable Integer id) {
        return ResponseEntity.ok(mesaService.reservarMesa(id));
    }

    @Override
    @PreAuthorize("hasAuthority('MESA_CANCELAR_RESERVA')")
    @PatchMapping("/{id}/cancelar-reserva")
    public ResponseEntity<MesaResponse> cancelarReserva(@PathVariable Integer id) {
        return ResponseEntity.ok(mesaService.cancelarReserva(id));
    }
}

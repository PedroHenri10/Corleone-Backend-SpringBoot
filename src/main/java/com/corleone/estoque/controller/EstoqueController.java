package com.corleone.estoque.controller;

import com.corleone.estoque.docs.EstoqueApi;
import com.corleone.estoque.dto.EstoqueAtualResponse;
import com.corleone.estoque.dto.EstoqueFilter;
import com.corleone.estoque.dto.EstoqueIngredienteResponse;
import com.corleone.estoque.dto.EstoqueRequest;
import com.corleone.estoque.dto.EstoqueResponse;
import com.corleone.estoque.dto.EstoqueResumoResponse;
import com.corleone.estoque.dto.MovimentoIngredienteFilter;
import com.corleone.estoque.dto.MovimentoIngredienteRequest;
import com.corleone.estoque.dto.MovimentoIngredienteResponse;
import com.corleone.estoque.dto.MovimentoIngredienteResumoResponse;
import com.corleone.estoque.service.EstoqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/api/estoques")
@RequiredArgsConstructor
public class EstoqueController implements EstoqueApi {

    private final EstoqueService service;

    @Override
    @PostMapping("/entrada")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<EstoqueResponse> entrada(@Valid @RequestBody EstoqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.entrada(request));
    }

    @Override
    @PostMapping("/saida")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<EstoqueResponse> saida(@Valid @RequestBody EstoqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saida(request));
    }

    @Override
    @PostMapping("/ajuste")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<EstoqueResponse> ajuste(@Valid @RequestBody EstoqueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajuste(request));
    }

    @Override
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<EstoqueResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Override
    @GetMapping
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<Page<EstoqueResumoResponse>> listar(@ParameterObject EstoqueFilter filter,
                                                              @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listar(filter, pageable));
    }

    @Override
    @GetMapping("/atual")
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<Page<EstoqueAtualResponse>> listarEstoqueAtual(@ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarEstoqueAtual(pageable));
    }

    @Override
    @PostMapping("/ingredientes/entrada")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<MovimentoIngredienteResponse> entradaIngrediente(
            @Valid @RequestBody MovimentoIngredienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.entradaIngrediente(request));
    }

    @Override
    @PostMapping("/ingredientes/saida")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<MovimentoIngredienteResponse> saidaIngrediente(
            @Valid @RequestBody MovimentoIngredienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saidaIngrediente(request));
    }

    @Override
    @PostMapping("/ingredientes/ajuste")
    @PreAuthorize("hasAuthority('ESTOQUE_MOVIMENTAR')")
    public ResponseEntity<MovimentoIngredienteResponse> ajusteIngrediente(
            @Valid @RequestBody MovimentoIngredienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.ajusteIngrediente(request));
    }

    @Override
    @GetMapping("/ingredientes/{id}")
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<MovimentoIngredienteResponse> buscarMovimentoIngrediente(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarMovimentoIngrediente(id));
    }

    @Override
    @GetMapping("/ingredientes")
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<Page<MovimentoIngredienteResumoResponse>> listarMovimentosIngrediente(
            @ParameterObject MovimentoIngredienteFilter filter,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarMovimentosIngrediente(filter, pageable));
    }

    @Override
    @GetMapping("/ingredientes/estoque")
    @PreAuthorize("hasAuthority('ESTOQUE_VISUALIZAR')")
    public ResponseEntity<Page<EstoqueIngredienteResponse>> listarEstoqueIngrediente(@ParameterObject Pageable pageable) {
        return ResponseEntity.ok(service.listarEstoqueIngrediente(pageable));
    }
}

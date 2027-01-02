package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoPeriodoRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoPeriodoResponse;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoPeriodoDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/contratoperiodo", "/api/tesoreria/core/contratoperiodo"})
@RequiredArgsConstructor
public class ContratoPeriodoController {

    private final ContratoPeriodoUseCase service;
    private final ContratoPeriodoDtoMapper mapper;

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/contrato/{contratoId}")
    public ResponseEntity<List<ContratoPeriodoResponse>> findAllByContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.findAllByContrato(contratoId).stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/contratofactura/{contratofacturaId}")
    public ResponseEntity<List<ContratoPeriodoResponse>> findAllByContratoFactura(
            @PathVariable Long contratofacturaId) {
        return ResponseEntity.ok(service.findAllByContratoFactura(contratofacturaId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/pendiente/{contratoId}")
    public ResponseEntity<List<ContratoPeriodoResponse>> findAllPendienteByContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.findAllPendienteByContrato(contratoId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/periodo/{contratoId}/{anho}/{mes}")
    public ResponseEntity<ContratoPeriodoResponse> findByPeriodo(@PathVariable Long contratoId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(mapper.toResponse(service.findByPeriodo(contratoId, anho, mes)));
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/{contratoPeriodoId}")
    public ResponseEntity<ContratoPeriodoResponse> findByContratoPeriodoId(@PathVariable Long contratoPeriodoId) {
        return ResponseEntity.ok(mapper.toResponse(service.findByContratoPeriodoId(contratoPeriodoId)));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ContratoPeriodoResponse> add(@RequestBody ContratoPeriodoRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(request))));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PutMapping("/{contratoperiodoId}")
    public ResponseEntity<ContratoPeriodoResponse> update(@RequestBody ContratoPeriodoRequest request,
            @PathVariable Long contratoperiodoId) {
        return ResponseEntity.ok(mapper.toResponse(service.update(mapper.toDomain(request), contratoperiodoId)));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @DeleteMapping("/{contratoPeriodoId}")
    public ResponseEntity<Void> deleteByContratoPeriodoId(@PathVariable Long contratoPeriodoId) {
        service.deleteByContratoPeriodoId(contratoPeriodoId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

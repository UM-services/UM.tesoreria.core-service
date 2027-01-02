package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.contable.cuenta.application.service.CuentaService;
import um.tesoreria.core.hexagonal.contable.cuenta.application.exception.CuentaConflictoException;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.dto.CuentaErrorResponse;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.dto.CuentaRequest;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.dto.CuentaResponse;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.dto.CuentaSearchResponse;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.dto.RecalculoGradosResponse;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.mapper.CuentaDtoMapper;

@RestController
@RequestMapping({"/cuenta", "/api/tesoreria/core/cuenta"})
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService service;
    private final CuentaDtoMapper mapper;

    @ExceptionHandler(CuentaConflictoException.class)
    public ResponseEntity<CuentaErrorResponse> conflicto(CuentaConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new CuentaErrorResponse(409, "Conflict", ex.getMessage()));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/sede/{geograficaId}/grado/{grado}")
    public ResponseEntity<List<CuentaResponse>> findBySedeYGrado(@PathVariable Integer geograficaId,
                                                               @PathVariable Integer grado) {
        return ResponseEntity.ok(service.findAllByGeograficaIdAndGrado(geograficaId, grado)
                .stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<CuentaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(mapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/cierreresultado")
    public ResponseEntity<List<CuentaResponse>> findAllByCierreResultado() {
        return ResponseEntity.ok(service.findAllByCierreResultado().stream().map(mapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/cierreactivopasivo")
    public ResponseEntity<List<CuentaResponse>> findAllByCierreActivoPasivo() {
        return ResponseEntity.ok(service.findAllByCierreActivoPasivo().stream().map(mapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/search/{visible}")
    public ResponseEntity<List<CuentaSearchResponse>> findByStrings(@RequestBody List<String> conditions, @PathVariable Boolean visible) {
        return ResponseEntity.ok(service.findByStrings(conditions, visible).stream().map(mapper::toSearchResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaResponse> findByCuenta(@PathVariable BigDecimal numeroCuenta) {
        return service.findByNumeroCuenta(numeroCuenta)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/id/{cuentaContableId}")
    public ResponseEntity<CuentaResponse> findByCuentaContableId(@PathVariable Long cuentaContableId) {
        return service.findByCuentaContableId(cuentaContableId)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<CuentaResponse> add(@RequestBody CuentaRequest request) {
        Cuenta cuenta = mapper.toDomain(request);
        return ResponseEntity.ok(mapper.toResponse(service.add(cuenta)));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaResponse> update(@RequestBody CuentaRequest request, @PathVariable BigDecimal numeroCuenta) {
        Cuenta cuenta = mapper.toDomain(request);
        return service.update(cuenta, numeroCuenta)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @DeleteMapping("/{numeroCuenta}")
    public ResponseEntity<Void> delete(@PathVariable BigDecimal numeroCuenta) {
        service.delete(numeroCuenta);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/recalculagrados")
    public ResponseEntity<String> recalculaGrados() {
        return ResponseEntity.ok(service.recalculaGrados());
    }

    @PostMapping("/recalcularGrados")
    @RequierePermiso(value = "contable.recalcular_grados", permitirServicio = true)
    public ResponseEntity<RecalculoGradosResponse> recalcularGrados() {
        return ResponseEntity.ok(mapper.toResponse(service.recalcularGradosYNombres()));
    }

}

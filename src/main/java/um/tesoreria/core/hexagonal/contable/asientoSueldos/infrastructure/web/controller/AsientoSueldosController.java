package um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.controller;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.application.exception.AsientoSueldosException;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.ConsultarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.EliminarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in.RegistrarAsientoSueldosUseCase;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto.AsientoSueldosRequest;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.dto.AsientoSueldosResponse;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.infrastructure.web.mapper.AsientoSueldosDtoMapper;

/**
 * Asiento de sueldos de haberes.
 *
 * <p>Sin {@code @RequierePermiso}: lo consume {@code haberes-core} por Feign, sin identidad de
 * usuario. La autorización se aplica en el frontend de haberes
 * ({@code contabilidad.imputacion_masiva.generar}).</p>
 */
@RestController
@RequestMapping({"/asientoSueldos", "/api/tesoreria/core/asientoSueldos"})
@RequiredArgsConstructor
public class AsientoSueldosController {

    private final RegistrarAsientoSueldosUseCase registrar;
    private final EliminarAsientoSueldosUseCase eliminar;
    private final ConsultarAsientoSueldosUseCase consultar;
    private final AsientoSueldosDtoMapper mapper;

    @ExceptionHandler(AsientoSueldosException.class)
    public ResponseEntity<Map<String, Object>> error(AsientoSueldosException ex) {
        return ResponseEntity.status(ex.getCodigo().status()).body(Map.of(
                "status", ex.getCodigo().status().value(),
                "error", ex.getCodigo().name(),
                "message", ex.getMessage()));
    }

    @ExceptionHandler(AsientoSueldosConflictoException.class)
    public ResponseEntity<Map<String, Object>> conflicto(AsientoSueldosConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "error", "CONFLICTO",
                "message", ex.getMessage()));
    }

    @PostMapping
    public ResponseEntity<AsientoSueldosResponse> registrar(@RequestBody AsientoSueldosRequest request) {
        return ResponseEntity.ok(mapper.toResponse(registrar.registrar(request.fecha(), request.numero(),
                request.vinculo(), request.concepto(), mapper.toLineas(request.lineas()))));
    }

    @GetMapping("/{fecha}/{orden}")
    public ResponseEntity<AsientoSueldosResponse> consultar(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer orden) {
        return ResponseEntity.ok(mapper.toResponse(consultar.consultar(fecha, orden)));
    }

    @DeleteMapping("/{fecha}/{orden}")
    public ResponseEntity<Void> eliminar(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer orden) {
        eliminar.eliminar(fecha, orden);
        return ResponseEntity.noContent().build();
    }
}

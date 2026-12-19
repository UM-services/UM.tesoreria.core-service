package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.web.dto.AsientoContableResponse;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.web.mapper.AsientoContableDtoMapper;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.exception.AsientoConflictoException;

import java.util.Map;

/**
 * Nombre de bean explícito: el controlador legacy {@code controller.facade.AsientoInflacionController}
 * tiene el mismo nombre de clase y los beans chocarían.
 */
@RestController("asientoInflacionHexagonalController")
@RequestMapping({"/asientoInflacion", "/api/tesoreria/core/asientoInflacion"})
@RequiredArgsConstructor
public class AsientoInflacionController {

    private final GenerarAsientoInflacionUseCase useCase;
    private final AsientoContableDtoMapper mapper;

    @ExceptionHandler(AsientoInflacionException.class)
    public ResponseEntity<Map<String, Object>> error(AsientoInflacionException ex) {
        return ResponseEntity.status(ex.getCodigo().status()).body(Map.of(
                "status", ex.getCodigo().status().value(),
                "error", ex.getCodigo().name(),
                "message", ex.getMessage()));
    }

    @ExceptionHandler(AsientoConflictoException.class)
    public ResponseEntity<Map<String, Object>> asientoConflicto(AsientoConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "error", "Conflict",
                "message", ex.getMessage()));
    }

    /** {@code variante}: {@code resultado} o {@code bienes-uso}. Calcula y graba en un solo paso. */
    @PostMapping("/{ejercicioId}/{variante}")
    public ResponseEntity<AsientoContableResponse> generar(@PathVariable Integer ejercicioId,
                                                           @PathVariable String variante) {
        return ResponseEntity.ok(mapper.toResponse(
                useCase.generar(ejercicioId, VarianteInflacion.desdeRuta(variante))));
    }

}
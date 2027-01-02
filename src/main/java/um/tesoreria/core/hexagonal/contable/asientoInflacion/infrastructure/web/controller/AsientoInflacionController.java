package um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionConflictoException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.AsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.GenerarAsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.dto.AsientoInflacionResponse;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.infrastructure.web.mapper.AsientoInflacionDtoMapper;

import java.util.Map;

@RestController
@RequestMapping({
        "/asientoinflacion",
        "/asientoInflacion",
        "/api/tesoreria/core/asientoinflacion",
        "/api/tesoreria/core/asientoInflacion"
})
@RequiredArgsConstructor
public class AsientoInflacionController {

    private final AsientoInflacionUseCase service;
    private final GenerarAsientoInflacionUseCase generarUseCase;
    private final AsientoInflacionDtoMapper mapper;

    @ExceptionHandler(AsientoInflacionConflictoException.class)
    public ResponseEntity<Map<String, Object>> asientoConflicto(AsientoInflacionConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "error", "Conflict",
                "message", ex.getMessage()));
    }

    @ExceptionHandler(AsientoInflacionException.class)
    public ResponseEntity<Map<String, Object>> error(AsientoInflacionException ex) {
        return ResponseEntity.status(ex.getCodigo().status()).body(Map.of(
                "status", ex.getCodigo().status().value(),
                "error", ex.getCodigo().name(),
                "message", ex.getMessage()));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/resultado/{ejercicioId}")
    public ResponseEntity<Void> generateAsientoInflacionResultado(@PathVariable Integer ejercicioId) {
        service.generateAsientoInflacionResultado(ejercicioId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/bienesuso/{ejercicioId}")
    public ResponseEntity<Void> generateAsientoInflacionBienesUso(@PathVariable Integer ejercicioId) {
        service.generateAsientoInflacionBienesUso(ejercicioId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /** {@code variante}: {@code resultado} o {@code bienes-uso}. Calcula y graba en un solo paso. */
    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/{ejercicioId}/{variante}")
    public ResponseEntity<AsientoInflacionResponse> generar(@PathVariable Integer ejercicioId,
                                                            @PathVariable String variante) {
        try {
            VarianteInflacion varianteInflacion = VarianteInflacion.desdeRuta(variante);
            return ResponseEntity.ok(mapper.toResponse(
                    generarUseCase.generar(ejercicioId, varianteInflacion)));
        } catch (IllegalArgumentException ex) {
            throw new AsientoInflacionException(Codigo.VARIANTE_INVALIDA, ex.getMessage());
        }
    }
}

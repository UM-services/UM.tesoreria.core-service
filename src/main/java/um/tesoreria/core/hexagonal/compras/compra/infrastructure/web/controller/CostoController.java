package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.compras.compra.application.service.CostoService;
import um.tesoreria.core.hexagonal.compras.compra.domain.model.AsignacionCosto;

import java.util.Map;

@RestController
@RequestMapping({"/costo", "/api/tesoreria/core/costo"})
@Slf4j
@RequiredArgsConstructor
public class CostoController {

    private final CostoService service;

    @ExceptionHandler(AsientoConflictoException.class)
    public ResponseEntity<Map<String, Object>> asientoConflicto(AsientoConflictoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                "status", 409,
                "error", "Conflict",
                "message", ex.getMessage()));
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/addAsignacion")
    public ResponseEntity<Boolean> addAsignacion(@RequestBody AsignacionCosto asignacionCosto) {
        return ResponseEntity.ok(service.addAsignacion(asignacionCosto));
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/deleteDesignacion/{entregaId}")
    public ResponseEntity<Boolean> deleteAsignacion(@PathVariable Long entregaId) {
        log.debug("DeleteDesignacion - {}", entregaId);
        return ResponseEntity.ok(service.deleteDesignacion(entregaId));
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/depurarGastosProveedor/{proveedorId}/{geograficaId}")
    public ResponseEntity<Boolean> depurarGastosProveedor(@PathVariable Integer proveedorId,
                                                          @PathVariable Integer geograficaId) {
        log.debug("DepurarGastosProveedor - {}/{}", proveedorId, geograficaId);
        return ResponseEntity.ok(service.depurarGastosProveedor(proveedorId, geograficaId));
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/recalcularAsignado/{proveedorArticuloId}")
    public ResponseEntity<Void> recalcularAsignado(@PathVariable Long proveedorArticuloId) {
        log.debug("Recalcular Asignado {}", proveedorArticuloId);
        service.recalcularAsignado(proveedorArticuloId);
        return ResponseEntity.ok().build();
    }
}

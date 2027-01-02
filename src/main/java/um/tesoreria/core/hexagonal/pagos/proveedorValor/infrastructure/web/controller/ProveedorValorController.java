package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.service.ProveedorValorService;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.web.mapper.ProveedorValorLegacyJsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/proveedorValor", "/api/tesoreria/core/proveedorValor"})
@RequiredArgsConstructor
public class ProveedorValorController {

    private final ProveedorValorService service;
    private final GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    private final ProveedorValorLegacyJsonMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/proveedorMovimiento/{proveedorMovimientoId}")
    public ResponseEntity<List<Map<String, Object>>> findAllByProveedorMovimientoId(
            @PathVariable Long proveedorMovimientoId) {
        return ResponseEntity.ok(service.findAllByProveedorMovimientoId(proveedorMovimientoId).stream()
                .map(this::legacy).toList());
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/{proveedorValorId}")
    public ResponseEntity<Map<String, Object>> findByProveedorValorId(@PathVariable Long proveedorValorId) {
        return ResponseEntity.ok(legacy(service.findByProveedorValorId(proveedorValorId)));
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/valorMovimiento/{valorMovimientoId}")
    public ResponseEntity<Map<String, Object>> findByValorMovimientoId(@PathVariable Long valorMovimientoId) {
        return ResponseEntity.ok(legacy(service.findByValorMovimientoId(valorMovimientoId)));
    }

    private Map<String, Object> legacy(ProveedorValor proveedorValor) {
        Object proveedorMovimiento = null;
        if (proveedorValor.proveedorMovimientoId() != null) {
            proveedorMovimiento = getProveedorMovimientoByIdUseCase
                    .getProveedorMovimientoById(proveedorValor.proveedorMovimientoId()).orElse(null);
        }
        return mapper.proveedorValor(proveedorValor, proveedorMovimiento);
    }
}

package um.tesoreria.core.hexagonal.contable.contabilidad.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.in.ContabilidadUseCase;

@RestController
@RequestMapping({"/contabilidad", "/api/tesoreria/core/contabilidad"})
@RequiredArgsConstructor
public class ContabilidadController {

    private final ContabilidadUseCase service;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/ajusteAsientoCosto/{proveedorMovimientoIdFactura}")
    public ResponseEntity<Boolean> ajusteAsientoCosto(@PathVariable Long proveedorMovimientoIdFactura) {
        return ResponseEntity.ok(service.ajusteAsientoCosto(proveedorMovimientoIdFactura));
    }
}

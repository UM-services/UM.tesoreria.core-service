package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoDetalleViewQueryService;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;

import java.util.List;

@RestController
@RequestMapping({"/ordenPagoDetalle", "/api/tesoreria/core/ordenPagoDetalle"})
@RequiredArgsConstructor
public class OrdenPagoDetalleController {

    private final OrdenPagoDetalleViewQueryService service;

    @RequierePermiso(value = "pagos.administrar", permitirServicio = true)
    @PostMapping("/search")
    public ResponseEntity<List<OrdenPagoDetalleView>> findByStrings(@RequestBody List<String> conditions) {
        return ResponseEntity.ok(service.findAllByStrings(conditions));
    }

}

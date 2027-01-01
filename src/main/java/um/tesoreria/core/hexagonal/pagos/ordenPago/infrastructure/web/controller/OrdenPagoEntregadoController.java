package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoEntregadoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoEntregado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoEntregadoUseCase;

@RestController
@RequestMapping({"/ordenPagoEntregado", "/api/tesoreria/core/ordenPagoEntregado"})
@RequiredArgsConstructor
public class OrdenPagoEntregadoController {

    private final GetOrdenPagoEntregadoUseCase service;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/{ordenPagoId}")
    public ResponseEntity<OrdenPagoEntregado> findByOrdenPagoId(@PathVariable Long ordenPagoId) {
        try {
            return ResponseEntity.ok(service.findByOrdenPagoId(ordenPagoId));
        } catch (OrdenPagoEntregadoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}

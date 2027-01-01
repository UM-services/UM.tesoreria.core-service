package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.CuentaMensualUseCase;

import java.util.List;

@RestController
@RequestMapping({"/cuentamensual", "/api/tesoreria/core/cuentamensual"})
@RequiredArgsConstructor
public class CuentaMensualController {

    private final CuentaMensualUseCase service;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/ingresos/{anho}/{mes}")
    public ResponseEntity<List<CuentaMensual>> findIngresosByMes(@PathVariable Integer anho,
                                                                 @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findIngresosByMes(anho, mes));
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/gastos/{anho}/{mes}")
    public ResponseEntity<List<CuentaMensual>> findGastosByMes(@PathVariable Integer anho,
                                                               @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findGastosByMes(anho, mes));
    }
}

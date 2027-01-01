package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.exception.CuentaMovimientoException;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto.CuentaMovimientoRequest;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto.CuentaMovimientoResponse;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.mapper.CuentaMovimientoDtoMapper;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.dto.CuentaMovimientoAsientoResponse;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.web.mapper.CuentaMovimientoAsientoDtoMapper;

@RestController
@RequestMapping({"/cuentaMovimiento", "/api/tesoreria/core/cuentaMovimiento"})
@RequiredArgsConstructor
public class CuentaMovimientoController {

    private final CuentaMovimientoService cuentaMovimientoService;
    private final CuentaMovimientoDtoMapper cuentaMovimientoDtoMapper;
    private final CuentaMovimientoAsientoDtoMapper cuentaMovimientoAsientoDtoMapper;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping({"/cuenta/{numeroCuenta}/{onlyOne}", "/{numeroCuenta}/{onlyOne}"})
    public ResponseEntity<List<CuentaMovimientoResponse>> findAllByNumeroCuenta(
            @PathVariable BigDecimal numeroCuenta, @PathVariable Boolean onlyOne) {
        List<CuentaMovimientoResponse> responses = cuentaMovimientoService.findAllByNumeroCuenta(numeroCuenta, onlyOne).stream()
                .map(cuentaMovimientoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/asiento/{fechaContable}/{ordenContable}")
    public ResponseEntity<List<CuentaMovimientoResponse>> findAllByAsiento(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fechaContable,
            @PathVariable Integer ordenContable) {
        List<CuentaMovimientoResponse> responses = cuentaMovimientoService.findAllByAsiento(fechaContable, ordenContable, 0, 2).stream()
                .map(cuentaMovimientoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/entregaDetalle/{proveedorMovimientoId}")
    public ResponseEntity<List<CuentaMovimientoAsientoResponse>> findAllEntregaDetalleByProveedorMovimientoId(
            @PathVariable Long proveedorMovimientoId) throws JacksonException {
        return ResponseEntity.ok(cuentaMovimientoService.findAllEntregaDetalleByProveedorMovimientoId(proveedorMovimientoId)
                .stream().map(cuentaMovimientoAsientoDtoMapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/entregaDetalle")
    public ResponseEntity<List<CuentaMovimientoAsientoResponse>> findAllEntregaDetalleByProveedorMovimientoIds(
            @RequestBody List<Long> proveedorMovimientoIds) throws JacksonException {
        return ResponseEntity.ok(cuentaMovimientoService.findAllEntregaDetalleByProveedorMovimientoIds(proveedorMovimientoIds)
                .stream().map(cuentaMovimientoAsientoDtoMapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/{cuentaMovimientoId}")
    public ResponseEntity<CuentaMovimientoResponse> findByCuentaMovimientoId(@PathVariable Long cuentaMovimientoId) {
        try {
            var domain = cuentaMovimientoService.findByCuentaMovimientoId(cuentaMovimientoId);
            return ResponseEntity.ok(cuentaMovimientoDtoMapper.toResponse(domain));
        } catch (CuentaMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}

package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ComprobanteEsOrdenPagoException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ComprobanteNoImprimibleException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.CompraImpresionResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.OrdenPagoImpresionResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoDetalleResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoRequest;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoResumenResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.mapper.ProveedorMovimientoDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/proveedorMovimiento", "/api/tesoreria/core/proveedorMovimiento"})
@RequiredArgsConstructor
public class ProveedorMovimientoController {

    private final ProveedorMovimientoService service;
    private final ProveedorMovimientoDtoMapper proveedorMovimientoDtoMapper;

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/eliminables/{ejercicioId}")
    public ResponseEntity<List<ProveedorMovimientoResponse>> findAllEliminables(@PathVariable Integer ejercicioId) {
        List<ProveedorMovimientoResponse> responses = service.findAllEliminables(ejercicioId).stream()
                .map(proveedorMovimientoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/asignables/{proveedorId}/{desde}/{hasta}/{geograficaId}/{todos}")
    public ResponseEntity<List<ProveedorMovimientoResponse>> findAllAsignables(
            @PathVariable Integer proveedorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta,
            @PathVariable Integer geograficaId,
            @PathVariable Boolean todos) {
        List<ProveedorMovimientoResponse> responses = service.findAllAsignables(proveedorId, desde, hasta, geograficaId, todos).stream()
                .map(proveedorMovimientoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{proveedorMovimientoId}")
    public ResponseEntity<ProveedorMovimientoResponse> findByProveedorMovimientoId(@PathVariable Long proveedorMovimientoId) {
        try {
            var domain = service.findByProveedorMovimientoId(proveedorMovimientoId);
            return ResponseEntity.ok(proveedorMovimientoDtoMapper.toResponse(domain));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/proveedor/{proveedorId}/{desde}/{hasta}/{geograficaId}")
    public ResponseEntity<List<ProveedorMovimientoResumenResponse>> findAllByProveedorAndFechaRange(
            @PathVariable Integer proveedorId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta,
            @PathVariable Integer geograficaId) {
        List<ProveedorMovimientoResumenResponse> responses = service
                .findAllByProveedorAndFechaRange(proveedorId, desde, hasta, geograficaId)
                .stream()
                .map(proveedorMovimientoDtoMapper::toResumen)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{proveedorMovimientoId}/detalle")
    public ResponseEntity<ProveedorMovimientoDetalleResponse> findDetalle(
            @PathVariable Long proveedorMovimientoId) {
        try {
            return ResponseEntity.ok(proveedorMovimientoDtoMapper.toDetalle(service.findDetalle(proveedorMovimientoId)));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{proveedorMovimientoId}/impresion")
    public ResponseEntity<OrdenPagoImpresionResponse> findImpresion(@PathVariable Long proveedorMovimientoId) {
        try {
            return ResponseEntity.ok(proveedorMovimientoDtoMapper
                    .toImpresion(service.findOrdenPagoImpresion(proveedorMovimientoId)));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (ComprobanteNoImprimibleException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/{proveedorMovimientoId}/impresion-compra")
    public ResponseEntity<CompraImpresionResponse> findImpresionCompra(@PathVariable Long proveedorMovimientoId) {
        try {
            return ResponseEntity.ok(proveedorMovimientoDtoMapper
                    .toImpresionCompra(service.findCompraImpresion(proveedorMovimientoId)));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (ComprobanteEsOrdenPagoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/ordenPago/{prefijo}/{numeroComprobante}")
    public ResponseEntity<ProveedorMovimientoResponse> findByOrdenPago(@PathVariable Integer prefijo,
                                                                       @PathVariable Long numeroComprobante) {
        try {
            var domain = service.findByOrdenPago(prefijo, numeroComprobante);
            return ResponseEntity.ok(proveedorMovimientoDtoMapper.toResponse(domain));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/lastOrdenPago/{prefijo}")
    public ResponseEntity<ProveedorMovimientoResponse> findLastOrdenPago(@PathVariable Integer prefijo) {
        try {
            var domain = service.findLastOrdenPago(prefijo);
            return ResponseEntity.ok(proveedorMovimientoDtoMapper.toResponse(domain));
        } catch (ProveedorMovimientoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ProveedorMovimientoResponse> add(@RequestBody ProveedorMovimientoRequest proveedorMovimientoRequest) {
        ProveedorMovimiento domain = proveedorMovimientoDtoMapper.toDomain(proveedorMovimientoRequest);
        ProveedorMovimiento created = service.createProveedorMovimiento(domain);
        return ResponseEntity.ok(proveedorMovimientoDtoMapper.toResponse(created));
    }
}
package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ComprobanteAnulacionException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.CompraNoEncontradoException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.PermisoInsuficienteException;
import um.tesoreria.core.hexagonal.compras.compra.application.service.CompraService;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.ValorMovimientoRequest;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.mapper.CompraDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/compra", "/api/tesoreria/core/compra"})
@Slf4j
public class CompraController {

    private final CompraService service;
    private final CompraDtoMapper mapper;

    public CompraController(CompraService service, CompraDtoMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/deleteComprobante/{proveedorMovimientoId}")
    public ResponseEntity<Boolean> deleteComprobante(@PathVariable Long proveedorMovimientoId) {
        try {
            service.deleteComprobante(proveedorMovimientoId);
            log.debug("Anulated Comprobante -> {}", proveedorMovimientoId);
            return ResponseEntity.ok(true);
        } catch (AsientoConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @DeleteMapping("/comprobante/{proveedorMovimientoId}")
    @RequierePermiso(value = "pagos.comprobantes.anular", permitirServicio = true)
    public ResponseEntity<Map<String, Object>> anularComprobante(
            @PathVariable Long proveedorMovimientoId,
            HttpServletRequest request) {
        Long userId = resolveUserId(request);
        try {
            service.anularComprobante(proveedorMovimientoId, userId);
            log.debug("Anulated Comprobante (comando Pagos) -> {}", proveedorMovimientoId);
            return ResponseEntity.ok(Map.of("anulado", true));
        } catch (ComprobanteAnulacionException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("motivos", e.getMotivos()));
        } catch (PermisoInsuficienteException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, e.getMessage());
        } catch (CompraNoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (AsientoConflictoException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "ASIENTO_CONFLICTO", "message", e.getMessage()));
        } catch (Exception e) {
            log.debug("ERROR Anulating Comprobante -> {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    private Long resolveUserId(HttpServletRequest request) {
        String header = request.getHeader(RequierePermisoInterceptor.USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/anulateValor/{valorMovimientoId}/{fechaContableAnulacion}")
    public ResponseEntity<Boolean> anulateValor(
            @PathVariable Long valorMovimientoId,
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fechaContableAnulacion) {
        try {
            service.anulateValor(valorMovimientoId, fechaContableAnulacion);
            return ResponseEntity.ok(true);
        } catch (AsientoConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/deleteValor/{valorMovimientoId}")
    public ResponseEntity<Boolean> deleteValor(@PathVariable Long valorMovimientoId) {
        try {
            service.deleteValor(valorMovimientoId);
            return ResponseEntity.ok(true);
        } catch (AsientoConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @RequierePermiso(value = "compras.administrar", permitirServicio = true)
    @PostMapping("/addValores/{proveedorMovimientoId}")
    public ResponseEntity<Boolean> addValores(
            @RequestBody List<ValorMovimientoRequest> valorMovimientos,
            @PathVariable Long proveedorMovimientoId) {
        try {
            service.addValores(proveedorMovimientoId,
                    valorMovimientos.stream().map(mapper::toData).toList());
            return ResponseEntity.ok(true);
        } catch (AsientoConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/anulateOPago/{proveedorMovimientoId}")
    public ResponseEntity<Boolean> anulateOPago(@PathVariable Long proveedorMovimientoId) {
        try {
            service.anulateOPago(proveedorMovimientoId);
            log.debug("Anulated OrdenPago -> {}", proveedorMovimientoId);
            return ResponseEntity.ok(true);
        } catch (AsientoConflictoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            log.debug("ERROR Anulating OrdenPago -> {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }
}

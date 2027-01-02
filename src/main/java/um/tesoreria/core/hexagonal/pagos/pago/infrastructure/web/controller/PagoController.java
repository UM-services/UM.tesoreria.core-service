package um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.pagos.pago.application.service.PagoService;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.ItemAsientoResponse;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.PagoMercadoPagoResponse;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.dto.PagoResponse;
import um.tesoreria.core.hexagonal.pagos.pago.infrastructure.web.mapper.PagoDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/pago")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService service;
    private final PagoDtoMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/registra/pago/mercadopago/{mercadoPagoContextId}")
    public ResponseEntity<PagoMercadoPagoResponse> registrarPagoMercadoPago(
            @PathVariable Long mercadoPagoContextId) {
        return ResponseEntity.ok(mapper.toResponse(service.registraPagoMP(mercadoPagoContextId)));
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/pagos/{tipoPagoId}/{fecha}")
    public ResponseEntity<List<PagoResponse>> getPagos(
            @PathVariable Integer tipoPagoId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) OffsetDateTime fecha) {
        return ResponseEntity.ok(service.getPagos(tipoPagoId, fecha).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/items/{tipoPagoId}/{fecha}")
    public ResponseEntity<List<ItemAsientoResponse>> getItems(
            @PathVariable Integer tipoPagoId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) OffsetDateTime fecha) {
        return ResponseEntity.ok(service.getItems(tipoPagoId, fecha).stream()
                .map(mapper::toResponse).toList());
    }
}

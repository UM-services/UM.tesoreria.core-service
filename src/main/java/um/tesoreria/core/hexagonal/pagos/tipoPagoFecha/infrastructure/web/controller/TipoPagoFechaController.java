package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.application.service.TipoPagoFechaService;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.dto.TipoPagoFechaResponse;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.infrastructure.web.mapper.TipoPagoFechaDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping({"/tipopagofecha", "/api/tesoreria/core/tipopagofecha"})
@RequiredArgsConstructor
public class TipoPagoFechaController {

    private final TipoPagoFechaService service;
    private final TipoPagoFechaDtoMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<List<TipoPagoFechaResponse>> findAllByFecha(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime fecha) {
        return ResponseEntity.ok(service.findAllByFecha(fecha).stream().map(mapper::toResponse).toList());
    }
}

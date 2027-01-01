package um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.pagos.tipoPago.application.service.TipoPagoService;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.dto.TipoPagoResponse;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.web.mapper.TipoPagoDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/tipopago", "/api/tesoreria/core/tipopago"})
@RequiredArgsConstructor
public class TipoPagoController {

    private final TipoPagoService service;
    private final TipoPagoDtoMapper dtoMapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<TipoPagoResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }
}

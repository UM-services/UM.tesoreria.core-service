package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto.PayPerTicRequest;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto.PayPerTicResponse;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.mapper.PayPerTicDtoMapper;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping({"/paypertic", "/api/tesoreria/core/paypertic"})
@RequiredArgsConstructor
public class PayPerTicController {

    private final PayPerTicUseCase service;
    private final PayPerTicDtoMapper mapper;

    @RequierePermiso(value = "chequeras.cobranzas.consultar", permitirServicio = true)
    @GetMapping("/periodo/{desde}/{hasta}")
    public ResponseEntity<List<PayPerTicResponse>> findAllByPeriodo(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime hasta) {
        return ResponseEntity.ok(service.findAllByPeriodo(desde, hasta).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "chequeras.cobranzas.importar", permitirServicio = true)
    @PutMapping("/{payperticId}")
    public ResponseEntity<PayPerTicResponse> update(@RequestBody PayPerTicRequest paypertic,
                                                   @PathVariable String payperticId) {
        return ResponseEntity.ok(mapper.toResponse(
                service.update(mapper.toDomain(paypertic), payperticId)));
    }

}

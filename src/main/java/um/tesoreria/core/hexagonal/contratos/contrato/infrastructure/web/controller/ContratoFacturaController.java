package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.contratos.contrato.application.exception.ContratoFacturaException;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoEnvioResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoFacturaRequest;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoFacturaResponse;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.mapper.ContratoFacturaDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping({"/contratofactura", "/api/tesoreria/core/contratofactura"})
@RequiredArgsConstructor
public class ContratoFacturaController {

    private final ContratoFacturaUseCase service;
    private final ContratoFacturaDtoMapper mapper;

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/pendientefacultad/{facultadId}/{geograficaId}")
    public ResponseEntity<List<ContratoFacturaResponse>> findAllPendienteByFacultad(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllPendienteByFacultad(facultadId, geograficaId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/pendientepersona/{personaId}/{documentoId}")
    public ResponseEntity<List<ContratoFacturaResponse>> findAllPendienteByPersona(@PathVariable BigDecimal personaId,
            @PathVariable Integer documentoId) {
        return ResponseEntity.ok(service.findAllPendienteByPersona(personaId, documentoId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/excluidopersona/{personaId}/{documentoId}")
    public ResponseEntity<List<ContratoFacturaResponse>> findAllExcluidoByPersona(@PathVariable BigDecimal personaId,
            @PathVariable Integer documentoId) {
        return ResponseEntity.ok(service.findAllExcluidoByPersona(personaId, documentoId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/contrato/{contratoId}")
    public ResponseEntity<List<ContratoFacturaResponse>> findAllByContrato(@PathVariable Long contratoId) {
        return ResponseEntity.ok(service.findAllByContrato(contratoId).stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/envios/{desde}/{hasta}")
    @RequierePermiso(value = "contratados.factura.consultar", permitirServicio = true)
    public ResponseEntity<List<ContratoEnvioResumen>> findAllEnvios(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime hasta) {
        return ResponseEntity.ok(service.findAllEnvios(desde, hasta).stream()
                .map(r -> new ContratoEnvioResumen(r.acreditacion(), r.envio(), r.cantidad(), r.total()))
                .toList());
    }

    @GetMapping("/envio/{fecha}/{envio}")
    @RequierePermiso(value = "contratados.factura.consultar", permitirServicio = true)
    public ResponseEntity<List<ContratoFacturaResponse>> findAllByEnvio(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha,
            @PathVariable Integer envio) {
        return ResponseEntity.ok(service.findAllByEnvio(fecha, envio).stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/{contratofacturaId}")
    public ResponseEntity<ContratoFacturaResponse> findByContratofacturaId(@PathVariable Long contratofacturaId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByContratofacturaId(contratofacturaId)));
        } catch (ContratoFacturaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/persona/{personaId}/{documentoId}")
    public ResponseEntity<ContratoFacturaResponse> findLastByPersona(@PathVariable BigDecimal personaId,
            @PathVariable Integer documentoId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findLastByPersona(personaId, documentoId)));
        } catch (ContratoFacturaException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ContratoFacturaResponse> add(@RequestBody ContratoFacturaRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(request))));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PutMapping("/{contratofacturaId}")
    public ResponseEntity<ContratoFacturaResponse> update(@RequestBody ContratoFacturaRequest request,
            @PathVariable Long contratofacturaId) {
        return ResponseEntity.ok(mapper.toResponse(service.update(mapper.toDomain(request), contratofacturaId)));
    }
}

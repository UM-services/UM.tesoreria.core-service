package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.FacturacionElectronicaRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.FacturacionElectronicaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper.FacturacionElectronicaDtoMapper;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/facturacionElectronica")
@RequiredArgsConstructor
public class FacturacionElectronicaController {

    private final FacturacionElectronicaService service;
    private final FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    private final FacturacionElectronicaDtoMapper mapper;

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<List<FacturacionElectronicaResponse>> findAllByChequera(
            @PathVariable Integer facultadId, @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId) {
        List<Long> chequeraPagoIds = findPagosByChequeraUseCase
                .findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(pago -> pago.getChequeraPagoId())
                .toList();
        return ResponseEntity.ok(service.findAllByChequeraPagoIds(chequeraPagoIds).stream()
                .map(this::toResponse).toList());
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/{facturacionElectronicaId}")
    public ResponseEntity<FacturacionElectronicaResponse> findByFacturacionElectronicaId(
            @PathVariable Long facturacionElectronicaId) {
        try {
            return ResponseEntity.ok(toResponse(service.findByFacturacionElectronicaId(facturacionElectronicaId)));
        } catch (FacturacionElectronicaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/pago/{chequeraPagoId}")
    public ResponseEntity<FacturacionElectronicaResponse> findByChequeraPagoId(
            @PathVariable Long chequeraPagoId) {
        try {
            return ResponseEntity.ok(toResponse(service.findByChequeraPagoId(chequeraPagoId)));
        } catch (FacturacionElectronicaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/pago/{chequeraPagoId}/existe")
    public ResponseEntity<Boolean> existsByChequeraPagoId(@PathVariable Long chequeraPagoId) {
        return ResponseEntity.ok(service.existsByChequeraPagoId(chequeraPagoId));
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/lote")
    public ResponseEntity<List<FacturacionElectronicaResponse>> addAll(
            @RequestBody List<FacturacionElectronicaRequest> facturaciones) {
        List<FacturacionElectronica> guardadas = service.addAll(
                facturaciones.stream().map(mapper::toDomain).toList());
        return ResponseEntity.ok(guardadas.stream().map(this::toResponse).toList());
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/periodo")
    public ResponseEntity<List<FacturacionElectronicaResponse>> findAllByPeriodo(
            @RequestParam OffsetDateTime fechaDesde, @RequestParam OffsetDateTime fechaHasta) {
        return ResponseEntity.ok(service.findAllByPeriodo(fechaDesde, fechaHasta).stream()
                .map(this::toResponse).toList());
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<FacturacionElectronicaResponse> add(
            @RequestBody FacturacionElectronicaRequest facturacionElectronica) {
        return ResponseEntity.ok(toResponse(service.add(mapper.toDomain(facturacionElectronica))));
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PutMapping("/{facturacionElectronicaId}")
    public ResponseEntity<FacturacionElectronicaResponse> update(
            @RequestBody FacturacionElectronicaRequest facturacionElectronica,
            @PathVariable Long facturacionElectronicaId) {
        return ResponseEntity.ok(toResponse(
                service.update(mapper.toDomain(facturacionElectronica), facturacionElectronicaId)));
    }

    private FacturacionElectronicaResponse toResponse(FacturacionElectronica facturacion) {
        Object pago = facturacion.getChequeraPagoId() == null ? null
                : getChequeraPagoByIdUseCase.getChequeraPagoById(facturacion.getChequeraPagoId()).orElse(null);
        Object comprobante = facturacion.getComprobanteId() == null ? null
                : getComprobanteByIdUseCase.getComprobanteById(facturacion.getComprobanteId()).orElse(null);
        return mapper.toResponse(facturacion, pago, comprobante);
    }
}

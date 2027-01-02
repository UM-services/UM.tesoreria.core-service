package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.TrabajoFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service.FacturacionElectronicaAutomaticaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.BackfillRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.BackfillResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.PaginaTrabajosResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.ProcesarRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.ResumenFacturacionAutomaticaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.ResultadoProcesamientoResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.TrabajoFacturacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto.TrabajosRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.mapper.FacturacionElectronicaAutomaticaDtoMapper;

@RestController
@RequestMapping("/api/tesoreria/core/chequera/facturacionElectronica/automatica")
@RequiredArgsConstructor
@Slf4j
public class FacturacionElectronicaAutomaticaController {

    private final FacturacionElectronicaAutomaticaService service;
    private final FacturacionElectronicaAutomaticaDtoMapper mapper;

    @GetMapping("/estado")
    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    public ResponseEntity<ResumenFacturacionAutomaticaResponse> estado() {
        return ResponseEntity.ok(mapper.toResponse(service.resumen()));
    }

    @PostMapping("/trabajos")
    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    public ResponseEntity<PaginaTrabajosResponse> trabajos(@RequestBody(required = false) TrabajosRequest request) {
        TrabajosRequest filtro = request == null ? new TrabajosRequest() : request;
        return ResponseEntity.ok(mapper.toResponse(
                service.listar(filtro.getEstado(), filtro.getPage(), filtro.getSize())));
    }

    @PostMapping("/procesar")
    @RequierePermiso(value = "chequeras.facturacionElectronica.procesar", permitirServicio = true)
    public ResponseEntity<ResultadoProcesamientoResponse> procesar(
            @RequestBody(required = false) ProcesarRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        Integer limite = request == null ? null : request.getLimite();
        log.info("Facturación automática: procesamiento manual solicitado por usuario {}", userId);
        return ResponseEntity.ok(mapper.toResponse(service.procesarAhora(limite)));
    }

    @PostMapping("/trabajo/{trabajoId}/reintentar")
    @RequierePermiso(value = "chequeras.facturacionElectronica.reintentar", permitirServicio = true)
    public ResponseEntity<TrabajoFacturacionResponse> reintentar(
            @PathVariable Long trabajoId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.reintentar(trabajoId, userId)));
        } catch (TrabajoFacturacionNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturacionElectronicaAutomaticaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/trabajo/{trabajoId}/reconciliar")
    @RequierePermiso(value = "chequeras.facturacionElectronica.reconciliar", permitirServicio = true)
    public ResponseEntity<TrabajoFacturacionResponse> reconciliar(
            @PathVariable Long trabajoId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            TrabajoFacturacion trabajo = service.reconciliar(trabajoId, userId);
            return ResponseEntity.ok(mapper.toResponse(trabajo));
        } catch (TrabajoFacturacionNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturacionElectronicaAutomaticaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/backfill")
    @RequierePermiso(value = "chequeras.facturacionElectronica.backfill", permitirServicio = true)
    public ResponseEntity<BackfillResponse> backfill(
            @RequestBody(required = false) BackfillRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        BackfillRequest filtro = request == null ? new BackfillRequest() : request;
        try {
            int encolados = service.backfill(filtro.getFechaDesde(), filtro.getFechaHasta(), filtro.getLimite());
            log.info("Facturación automática: backfill de {} pago(s) por usuario {}", encolados, userId);
            return ResponseEntity.ok(BackfillResponse.builder().encolados(encolados).build());
        } catch (IllegalArgumentException | FacturacionElectronicaAutomaticaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}

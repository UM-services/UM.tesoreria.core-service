package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturadorReciboException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaChequeraService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DelegacionRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DelegacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.DetalleFacturacionElectronicaResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.EnvioReciboResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto.RangoRecibosRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper.FacturacionElectronicaChequeraDtoMapper;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/tesoreria/core/chequera/facturacionElectronica")
@RequiredArgsConstructor
public class FacturacionElectronicaChequeraController {

    private static final String XLSX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final FacturacionElectronicaChequeraService service;
    private final FacturacionElectronicaChequeraDtoMapper dtoMapper;

    @GetMapping("/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    @RequierePermiso("chequeras.facturacionElectronica.consultar")
    public ResponseEntity<DetalleFacturacionElectronicaResponse> getDetalle(
            @PathVariable Integer facultadId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(
                    service.getDetalle(userId, facultadId, tipoChequeraId, chequeraSerieId)));
        } catch (FacturacionElectronicaChequeraNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturacionElectronicaChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping("/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/delegacion")
    @RequierePermiso("chequeras.facturacionElectronica.delegar")
    public ResponseEntity<DelegacionResponse> saveDelegacion(
            @PathVariable Integer facultadId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId,
            @RequestBody DelegacionRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.saveDelegacion(userId, facultadId,
                    tipoChequeraId, chequeraSerieId, dtoMapper.toDomain(request))));
        } catch (FacturacionElectronicaChequeraNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturacionElectronicaChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/delegacion")
    @RequierePermiso("chequeras.facturacionElectronica.eliminar")
    public ResponseEntity<Void> deleteDelegacion(
            @PathVariable Integer facultadId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            service.deleteDelegacion(userId, facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.noContent().build();
        } catch (FacturacionElectronicaChequeraNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturacionElectronicaChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/recibo/{facturacionElectronicaId}/enviar")
    @RequierePermiso("chequeras.facturacionElectronica.enviar")
    public ResponseEntity<EnvioReciboResponse> enviarRecibo(
            @PathVariable Long facturacionElectronicaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            return ResponseEntity.ok(new EnvioReciboResponse(
                    service.enviarRecibo(userId, facturacionElectronicaId)));
        } catch (FacturacionElectronicaChequeraNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (FacturadorReciboException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, e.getMessage());
        } catch (FacturacionElectronicaChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/recibos-emitidos")
    @RequierePermiso("chequeras.facturacionElectronica.recibosEmitidos")
    public ResponseEntity<byte[]> generarRecibosEmitidos(
            @RequestBody RangoRecibosRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            LocalDate fechaDesde = request == null ? null : request.getFechaDesde();
            LocalDate fechaHasta = request == null ? null : request.getFechaHasta();
            byte[] content = service.generarRecibosEmitidos(userId, fechaDesde, fechaHasta);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(XLSX_CONTENT_TYPE));
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename("recibos-emitidos.xlsx")
                    .build());
            headers.setContentLength(content.length);
            return ResponseEntity.ok().headers(headers).body(content);
        } catch (FacturacionElectronicaChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}

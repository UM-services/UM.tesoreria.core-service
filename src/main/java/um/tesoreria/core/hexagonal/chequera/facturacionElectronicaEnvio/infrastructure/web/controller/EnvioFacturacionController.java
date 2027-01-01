package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.controller;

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
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionConflictException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.service.EnvioFacturacionService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.EnvioFacturacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.EnvioReclamadoResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.ReclamarEnviosRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.ReenvioReciboResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.RegistrarResultadoEnvioRequest;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.dto.ResumenEnvioFacturacionResponse;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.web.mapper.EnvioFacturacionDtoMapper;

import java.util.List;

@RestController
@RequestMapping("/api/tesoreria/core/chequera/facturacionElectronica/envio")
@RequiredArgsConstructor
@Slf4j
public class EnvioFacturacionController {

    private final EnvioFacturacionService service;
    private final EnvioFacturacionDtoMapper mapper;

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/reclamar")
    public ResponseEntity<List<EnvioReclamadoResponse>> reclamar(
            @RequestBody(required = false) ReclamarEnviosRequest request) {
        try {
            ReclamarEnviosRequest filtro = request == null ? new ReclamarEnviosRequest() : request;
            List<EnvioReclamadoResponse> reclamados = service.reclamar(filtro.getLote(), filtro.getLeaseSegundos())
                    .stream().map(mapper::toReclamado).toList();
            return ResponseEntity.ok(reclamados);
        } catch (EnvioFacturacionException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/{facturacionElectronicaId}/resultado")
    public ResponseEntity<EnvioFacturacionResponse> registrarResultado(
            @PathVariable Long facturacionElectronicaId,
            @RequestBody RegistrarResultadoEnvioRequest request) {
        try {
            if (request == null) {
                throw new EnvioFacturacionException("Faltan datos del resultado del envío");
            }
            EstadoEnvioFacturacion estado = parsearEstado(request.getEstado());
            EnvioFacturacion envio = service.registrarResultado(facturacionElectronicaId,
                    request.getLeaseToken(), estado, request.getErrorCodigo(),
                    request.getErrorMensaje(), request.getProximoIntento());
            return ResponseEntity.ok(mapper.toResponse(envio));
        } catch (EnvioFacturacionNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (EnvioFacturacionConflictException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (EnvioFacturacionException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/{facturacionElectronicaId}/reenviar")
    @RequierePermiso(value = "chequeras.facturacionElectronica.enviar", permitirServicio = true)
    public ResponseEntity<ReenvioReciboResponse> reenviar(
            @PathVariable Long facturacionElectronicaId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            EnvioFacturacion envio = service.reenviar(userId, facturacionElectronicaId);
            log.info("Facturación electrónica: reenvío encolado para {} por usuario {}",
                    facturacionElectronicaId, userId);
            return ResponseEntity.ok(ReenvioReciboResponse.builder()
                    .mensaje("Reenvío encolado")
                    .envio(mapper.toResponse(envio))
                    .build());
        } catch (EnvioFacturacionNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (EnvioFacturacionConflictException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (EnvioFacturacionException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/resumen")
    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    public ResponseEntity<ResumenEnvioFacturacionResponse> resumen(
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.resumen(userId)));
        } catch (EnvioFacturacionException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private EstadoEnvioFacturacion parsearEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new EnvioFacturacionException("Falta el estado del envío");
        }
        try {
            return EstadoEnvioFacturacion.valueOf(estado.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new EnvioFacturacionException("Estado de envío inválido: " + estado);
        }
    }
}

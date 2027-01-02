package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.TesoreriaEstadoGatewayException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.service.EstadoChequeraService;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.EstadoChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.HabilitacionDeudorRequest;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.HabilitacionDeudorResponse;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.RecalcularPagadoResponse;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper.EstadoChequeraDtoMapper;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper.HabilitacionDeudorDtoMapper;

@RestController
@RequestMapping("/api/tesoreria/core/chequera")
@RequiredArgsConstructor
public class EstadoChequeraController {

    private final EstadoChequeraService service;
    private final EstadoChequeraDtoMapper dtoMapper;
    private final HabilitacionDeudorDtoMapper habilitacionDeudorDtoMapper;
    private final SedeAccessValidator sedeAccessValidator;

    @Operation(summary = "Estado de una chequera: datos del titular, cuotas por producto con sus subtotales y adhesión al débito automático. Cada cuota trae su estado (BAJA, COMPENSADA, PAGADA, A_DEFINIR, VENCIDA, PENDIENTE) y cada producto su deuda (total - pagado), calculados en el servidor. Lo consumen report-service (PDF \"Estado de Chequera\") y el frontend.")
    @RequierePermiso(value = "chequeras.estado.consultar", permitirServicio = true)
    @GetMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}")
    public ResponseEntity<EstadoChequeraResponse> getEstadoChequera(@PathVariable Integer facultadId,
                                                                    @PathVariable Integer tipoChequeraId,
                                                                    @PathVariable Long chequeraSerieId,
                                                                    @PathVariable Integer alternativaId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.getEstadoChequera(facultadId, tipoChequeraId,
                    chequeraSerieId, alternativaId)));
        } catch (ChequeraSerieEstadoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Recalcula el estado pagado de las cuotas de una chequera a partir de los pagos registrados (paridad con «Recalcular Pagado» del legacy). No crea ni borra pagos: sólo vuelve a marcar cada cuota afectada y sus totales.")
    @PostMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/recalcularPagado")
    @RequierePermiso(value = "chequeras.modificar", permitirServicio = true)
    public ResponseEntity<RecalcularPagadoResponse> recalcularPagado(@PathVariable Integer facultadId,
                                                                    @PathVariable Integer tipoChequeraId,
                                                                    @PathVariable Long chequeraSerieId,
                                                                    @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                                            required = false) Long userId) {
        try {
            sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
            int cuotas = service.recalcularPagado(facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.ok(new RecalcularPagadoResponse(cuotas));
        } catch (ChequeraSerieEstadoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @Operation(summary = "Estado de habilitación manual de un deudor: si existe, manual, fecha tope y observaciones. La deuda actual se calcula sobre la chequera indicada.")
    @GetMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/habilitacionDeudor")
    @RequierePermiso(value = "chequeras.habilitarDeudor", permitirServicio = true)
    public ResponseEntity<HabilitacionDeudorResponse> getHabilitacionDeudor(
            @PathVariable Integer facultadId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
        try {
            return ResponseEntity.ok(habilitacionDeudorDtoMapper.toResponse(
                    service.findHabilitacionDeudor(facultadId, tipoChequeraId, chequeraSerieId)));
        } catch (ChequeraSerieEstadoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "La facultad no respondió");
        }
    }

    @Operation(summary = "Habilita/deshabilita a un deudor hasta una fecha tope (paridad con el botón «Habilitar» de frmEstChequera). Guarda tesestado y su histórico en la base de la facultad.")
    @PutMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/habilitacionDeudor")
    @RequierePermiso(value = "chequeras.habilitarDeudor", permitirServicio = true)
    public ResponseEntity<HabilitacionDeudorResponse> saveHabilitacionDeudor(
            @PathVariable Integer facultadId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Long chequeraSerieId,
            @RequestBody HabilitacionDeudorRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        try {
            sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.ok(habilitacionDeudorDtoMapper.toResponse(
                    service.saveHabilitacionDeudor(facultadId, tipoChequeraId, chequeraSerieId,
                            habilitacionDeudorDtoMapper.toSolicitud(request))));
        } catch (HabilitacionDeudorException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ChequeraSerieEstadoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (TesoreriaEstadoGatewayException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, e.getMessage());
        }
    }
}
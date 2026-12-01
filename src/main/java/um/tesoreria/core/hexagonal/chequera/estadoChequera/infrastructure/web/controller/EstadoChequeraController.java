package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.service.EstadoChequeraService;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.EstadoChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.dto.RecalcularPagadoResponse;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.web.mapper.EstadoChequeraDtoMapper;

@RestController
@RequestMapping("/api/tesoreria/core/chequera")
@RequiredArgsConstructor
public class EstadoChequeraController {

    private final EstadoChequeraService service;
    private final EstadoChequeraDtoMapper dtoMapper;
    private final SedeAccessValidator sedeAccessValidator;

    @Operation(summary = "Estado de una chequera: datos del titular, cuotas por producto con sus subtotales y adhesión al débito automático. Cada cuota trae su estado (BAJA, COMPENSADA, PAGADA, A_DEFINIR, VENCIDA, PENDIENTE) y cada producto su deuda (total - pagado), calculados en el servidor. Lo consumen report-service (PDF \"Estado de Chequera\") y el frontend.")
    @GetMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}")
    public ResponseEntity<EstadoChequeraResponse> getEstadoChequera(@PathVariable Integer facultadId,
                                                                    @PathVariable Integer tipoChequeraId,
                                                                    @PathVariable Long chequeraSerieId,
                                                                    @PathVariable Integer alternativaId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.getEstadoChequera(facultadId, tipoChequeraId,
                    chequeraSerieId, alternativaId)));
        } catch (ChequeraSerieException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @Operation(summary = "Recalcula el estado pagado de las cuotas de una chequera a partir de los pagos registrados (paridad con «Recalcular Pagado» del legacy). No crea ni borra pagos: sólo vuelve a marcar cada cuota afectada y sus totales.")
    @PostMapping("/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/recalcularPagado")
    @RequierePermiso("chequeras.modificar")
    public ResponseEntity<RecalcularPagadoResponse> recalcularPagado(@PathVariable Integer facultadId,
                                                                    @PathVariable Integer tipoChequeraId,
                                                                    @PathVariable Long chequeraSerieId,
                                                                    @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                                            required = false) Long userId) {
        try {
            sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
            int cuotas = service.recalcularPagado(facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.ok(new RecalcularPagadoResponse(cuotas));
        } catch (ChequeraSerieException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
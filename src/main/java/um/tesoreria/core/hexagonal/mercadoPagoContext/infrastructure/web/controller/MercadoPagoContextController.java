package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.exception.MercadoPagoContextException;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoContextService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.PreferenciasPendientesSweepService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.ConsistenciaContextoRequest;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.ConsistenciaContextoResponse;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.MercadoPagoContextResponse;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.PreferenciasSweepRequest;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.dto.PreferenciasSweepResponse;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.mapper.ConsistenciaContextoDtoMapper;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.mapper.MercadoPagoContextDtoMapper;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.web.mapper.PreferenciasSweepDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tesoreria/core/mercadoPagoContext")
@RequiredArgsConstructor
public class MercadoPagoContextController {

    private final MercadoPagoContextService service;
    private final MercadoPagoContextDtoMapper dtoMapper;
    private final VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;
    private final ConsistenciaContextoDtoMapper consistenciaContextoDtoMapper;
    private final PreferenciasPendientesSweepService preferenciasPendientesSweepService;
    private final PreferenciasSweepDtoMapper preferenciasSweepDtoMapper;

    /**
     * Verifica que el contexto activo coincida con el par vencimiento/importe que corresponde
     * publicar. Si no coincide y hay preferencia emitida, la actualiza conservando el mismo
     * {@code init_point}; nunca crea una preferencia nueva.
     */
    @RequierePermiso(value = "pagos.mercadopago.administrar", permitirServicio = true)
    @PostMapping("/consistencia/cuota/{chequeraCuotaId}")
    public ResponseEntity<ConsistenciaContextoResponse> verificarConsistencia(
            @PathVariable Long chequeraCuotaId,
            @RequestBody(required = false) ConsistenciaContextoRequest request) {
        boolean dryRun = request != null && Boolean.TRUE.equals(request.dryRun());
        var resultado = verificarConsistenciaCuotaUseCase.verificar(chequeraCuotaId, dryRun);
        if (resultado.getEstado() == EstadoConsistencia.CUOTA_NO_ENCONTRADA) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, resultado.getError());
        }
        return ResponseEntity.ok(consistenciaContextoDtoMapper.toResponse(resultado));
    }

    /**
     * Dispara a demanda el barrido de preferencias pendientes (la misma corrida del cron diario).
     */
    @RequierePermiso(value = "pagos.mercadopago.administrar", permitirServicio = true)
    @PostMapping("/preferencias/pendientes/run")
    public ResponseEntity<PreferenciasSweepResponse> ejecutarBarrido(
            @RequestBody(required = false) PreferenciasSweepRequest request) {
        boolean dryRun = request != null && Boolean.TRUE.equals(request.dryRun());
        return ResponseEntity.ok(preferenciasSweepDtoMapper.toResponse(
                preferenciasPendientesSweepService.ejecutar(dryRun)));
    }

    /** Cantidad de contextos en la cola del barrido (changed=1 de cuotas pendientes). */
    @RequierePermiso(value = "pagos.mercadopago.consultar", permitirServicio = true)
    @GetMapping("/preferencias/pendientes")
    public ResponseEntity<Long> contarPendientes() {
        return ResponseEntity.ok(preferenciasPendientesSweepService.pendientes());
    }

    @RequierePermiso(value = "pagos.mercadopago.consultar", permitirServicio = true)
    @GetMapping("/cuota/activo/{chequeraCuotaId}")
    public ResponseEntity<MercadoPagoContextResponse> findActivoByChequeraCuotaId(@PathVariable Long chequeraCuotaId) {
        try {
            var domain = service.findActiveByChequeraCuotaId(chequeraCuotaId);
            return ResponseEntity.ok(dtoMapper.toResponse(domain));
        } catch (MercadoPagoContextException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "pagos.mercadopago.consultar", permitirServicio = true)
    @GetMapping("/{mercadoPagoContextId}")
    public ResponseEntity<MercadoPagoContextResponse> findByMercadoPagoContextId(@PathVariable Long mercadoPagoContextId) {
        try {
            var domain = service.findByMercadoPagoContextId(mercadoPagoContextId);
            return ResponseEntity.ok(dtoMapper.toResponse(domain));
        } catch (MercadoPagoContextException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /**
     * @deprecated Flujo legado de barrido (90 días). Lo reemplaza
     * {@code POST /api/tesoreria/core/mercadopago/renovaciones}, que filtra cuotas pagadas,
     * calcula el vencimiento destino y pagina. Se mantiene solo por compatibilidad.
     */
    @Deprecated
    @RequierePermiso(value = "pagos.mercadopago.consultar", permitirServicio = true)
    @GetMapping("/all/active/to/change")
    public ResponseEntity<List<Long>> findAllActiveToChange() {
        return ResponseEntity.ok(service.findAllActiveToChange());
    }

    @RequierePermiso(value = "pagos.mercadopago.consultar", permitirServicio = true)
    @GetMapping("/pagos/sin/imputar")
    public ResponseEntity<List<MercadoPagoContextResponse>> findAllSinImputar() {
        List<MercadoPagoContextResponse> responses = service.findAllSinImputar().stream()
                .map(dtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

}

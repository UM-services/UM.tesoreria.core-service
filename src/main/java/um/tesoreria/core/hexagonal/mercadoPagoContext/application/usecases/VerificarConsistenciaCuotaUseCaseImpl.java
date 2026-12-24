package um.tesoreria.core.hexagonal.mercadoPagoContext.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.ConsistenciaCuotaContextoPolicy;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.CuotaLockRegistry;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.VencimientoMercadoPagoResolver;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaPatch;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.ChequeraCuotaCorePort;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;

/**
 * Verifica que el par {@code (fecha_vencimiento, importe)} del contexto activo coincida con el par
 * que corresponde publicar para la cuota (resolver de vencimientos). Si no coincide, actualiza la
 * preferencia existente con {@code PUT}, conservando el mismo {@code init_point}.
 *
 * <p>Con {@code crearSiFalta = true} (barrido diario): si no hay preferencia, la crea; si no hay
 * contexto, lo crea. Con {@code false} (endpoint manual) nunca crea: si falta el link, deja el
 * contexto pendiente ({@code changed = 1}) para que el barrido lo tome.</p>
 *
 * <p>La actualización de la preferencia la persiste el servicio de Mercado Pago mediante el
 * {@code PATCH} al core; acá se relee el contexto para confirmar que quedó consistente.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VerificarConsistenciaCuotaUseCaseImpl implements VerificarConsistenciaCuotaUseCase {

    private static final byte ACTIVO = 1;
    private static final byte PENDIENTE = 1;

    private final ChequeraCuotaCorePort chequeraCuotaCorePort;
    private final MercadoPagoContextRepository contextoRepository;
    private final VencimientoMercadoPagoResolver vencimientoResolver;
    private final ConsistenciaCuotaContextoPolicy policy;
    private final MercadoPagoPreferenceGateway preferenceGateway;
    private final CuotaLockRegistry cuotaLockRegistry;
    private final Clock clock;

    @Override
    public ConsistenciaContexto verificar(Long chequeraCuotaId, boolean dryRun) {
        return verificar(chequeraCuotaId, dryRun, false);
    }

    @Override
    public ConsistenciaContexto verificar(Long chequeraCuotaId, boolean dryRun, boolean crearSiFalta) {
        if (chequeraCuotaId == null) {
            throw new IllegalArgumentException("chequeraCuotaId es obligatorio");
        }
        return cuotaLockRegistry.withLock(chequeraCuotaId,
                () -> doVerificar(chequeraCuotaId, dryRun, crearSiFalta));
    }

    private ConsistenciaContexto doVerificar(Long chequeraCuotaId, boolean dryRun, boolean crearSiFalta) {
        ChequeraCuotaCore cuota;
        try {
            var optional = chequeraCuotaCorePort.findById(chequeraCuotaId);
            if (optional.isEmpty()) {
                return ConsistenciaContexto.builder()
                        .chequeraCuotaId(chequeraCuotaId)
                        .dryRun(dryRun)
                        .estado(EstadoConsistencia.CUOTA_NO_ENCONTRADA)
                        .error("Cannot find ChequeraCuota " + chequeraCuotaId)
                        .build();
            }
            cuota = optional.get();
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().startsWith("Cannot find ChequeraCuota ")) {
                return ConsistenciaContexto.builder()
                        .chequeraCuotaId(chequeraCuotaId)
                        .dryRun(dryRun)
                        .estado(EstadoConsistencia.CUOTA_NO_ENCONTRADA)
                        .error(e.getMessage())
                        .build();
            }
            throw e;
        }

        if (noAplica(cuota)) {
            return ConsistenciaContexto.builder()
                    .chequeraCuotaId(chequeraCuotaId)
                    .cuotaKey(cuota.cuotaKey())
                    .dryRun(dryRun)
                    .estado(EstadoConsistencia.CUOTA_NO_APLICA)
                    .build();
        }

        // Mismo criterio de "hoy" que MercadoPagoCoreService.buildContext (fecha UTC), para que
        // el par destino no difiera del que se publica en la consulta de deuda.
        var hoy = LocalDate.now(clock.withZone(ZoneOffset.UTC))
                .atStartOfDay().atOffset(ZoneOffset.UTC);
        var destino = resolverDestino(cuota, hoy);
        var contextos = contextoRepository.findAllByChequeraCuotaIdAndActivo(chequeraCuotaId, ACTIVO);

        if (contextos.isEmpty()) {
            var builder = ConsistenciaContexto.builder()
                    .chequeraCuotaId(chequeraCuotaId)
                    .cuotaKey(cuota.cuotaKey())
                    .dryRun(dryRun)
                    .contextosActivos(0);
            if (destino == null) {
                return builder
                        .estado(EstadoConsistencia.SIN_VENCIMIENTO_VIGENTE)
                        .error("La cuota no tiene un par vencimiento/importe publicable")
                        .build();
            }
            builder.fechaVencimientoDespues(destino.fechaVencimiento()).importeDespues(destino.importe());
            if (dryRun || !crearSiFalta) {
                return builder.estado(EstadoConsistencia.SIN_CONTEXTO).build();
            }
            return crearContextoYPreferencia(cuota, destino, builder);
        }

        var contexto = contextos.stream()
                .max(Comparator.comparing(MercadoPagoContext::getMercadoPagoContextId))
                .orElseThrow();
        var builder = ConsistenciaContexto.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .cuotaKey(cuota.cuotaKey())
                .mercadoPagoContextId(contexto.getMercadoPagoContextId())
                .preferenceId(contexto.getPreferenceId())
                .initPoint(contexto.getInitPoint())
                .dryRun(dryRun)
                .contextosActivos(contextos.size())
                .fechaVencimientoAntes(contexto.getFechaVencimiento())
                .importeAntes(contexto.getImporte());

        if (destino == null) {
            return builder
                    .estado(EstadoConsistencia.SIN_VENCIMIENTO_VIGENTE)
                    .error("La cuota no tiene un par vencimiento/importe publicable")
                    .build();
        }
        builder.fechaVencimientoDespues(destino.fechaVencimiento()).importeDespues(destino.importe());

        if (policy.esConsistente(contexto, destino)) {
            return builder
                    .consistente(true)
                    .estado(EstadoConsistencia.CONSISTENTE)
                    .build();
        }

        if (dryRun) {
            return builder
                    .estado(EstadoConsistencia.INCONSISTENTE)
                    .build();
        }

        boolean tienePreferencia = contexto.getPreferenceId() != null && contexto.getInitPoint() != null;
        if (!tienePreferencia) {
            // Deja el contexto con el par vigente y changed=1: si no se crea ahora, el barrido
            // nocturno lo toma (la cola es changed=1).
            contextoRepository.updatePreferencia(new PreferenciaPatch(
                            destino.fechaVencimiento(), destino.importe(), null, null, null,
                            PENDIENTE, OffsetDateTime.now(clock)),
                    contexto.getMercadoPagoContextId());
            contexto.setFechaVencimiento(destino.fechaVencimiento());
            contexto.setImporte(destino.importe());
            contexto.setChanged(PENDIENTE);
            if (crearSiFalta) {
                return crearPreferencia(cuota, contexto, destino, builder);
            }
            return builder
                    .consistente(true)
                    .actualizado(true)
                    .estado(EstadoConsistencia.SIN_PREFERENCIA)
                    .build();
        }

        contexto.setFechaVencimiento(destino.fechaVencimiento());
        contexto.setImporte(destino.importe());
        contexto.setChanged(PENDIENTE);
        return actualizarPreferencia(cuota, contexto, destino, builder);
    }

    private ConsistenciaContexto crearContextoYPreferencia(ChequeraCuotaCore cuota, VencimientoMercadoPago destino,
                                                           ConsistenciaContexto.ConsistenciaContextoBuilder builder) {
        var contexto = contextoRepository.save(MercadoPagoContext.builder()
                .chequeraCuotaId(cuota.chequeraCuotaId())
                .fechaVencimiento(destino.fechaVencimiento())
                .importe(destino.importe())
                .changed(PENDIENTE)
                .activo(ACTIVO)
                .importePagado(BigDecimal.ZERO)
                .build());
        builder.mercadoPagoContextId(contexto.getMercadoPagoContextId()).contextosActivos(1);
        return crearPreferencia(cuota, contexto, destino, builder);
    }

    private ConsistenciaContexto crearPreferencia(ChequeraCuotaCore cuota, MercadoPagoContext contexto,
                                                  VencimientoMercadoPago destino,
                                                  ConsistenciaContexto.ConsistenciaContextoBuilder builder) {
        return llamarMercadoPago(cuota, contexto, destino, builder, EstadoConsistencia.CREADO);
    }

    private ConsistenciaContexto actualizarPreferencia(ChequeraCuotaCore cuota, MercadoPagoContext contexto,
                                                       VencimientoMercadoPago destino,
                                                       ConsistenciaContexto.ConsistenciaContextoBuilder builder) {
        return llamarMercadoPago(cuota, contexto, destino, builder, EstadoConsistencia.ACTUALIZADO);
    }

    private ConsistenciaContexto llamarMercadoPago(ChequeraCuotaCore cuota, MercadoPagoContext contexto,
                                                   VencimientoMercadoPago destino,
                                                   ConsistenciaContexto.ConsistenciaContextoBuilder builder,
                                                   EstadoConsistencia exito) {
        try {
            var respuesta = preferenceGateway.createPreference(UMPreferenceMPDto.builder()
                    .mercadoPagoContext(contexto)
                    .chequeraCuota(cuota.raw())
                    .build());
            if (respuesta == null) {
                return builder
                        .estado(EstadoConsistencia.PREFERENCIA_NO_ENCONTRADA)
                        .error("Mercado Pago no devolvió la preferencia")
                        .build();
            }
        } catch (RuntimeException e) {
            log.warn("Consistencia MP - cuota {}: fallo al actualizar la preferencia: {}",
                    cuota.chequeraCuotaId(), e.getMessage());
            return builder
                    .estado(EstadoConsistencia.ERROR)
                    .error(e.getMessage())
                    .build();
        }
        return confirmarPersistencia(contexto, destino, builder, exito);
    }

    private ConsistenciaContexto confirmarPersistencia(MercadoPagoContext contexto,
                                                       VencimientoMercadoPago destino,
                                                       ConsistenciaContexto.ConsistenciaContextoBuilder builder,
                                                       EstadoConsistencia exito) {
        var persistido = contextoRepository.findByMercadoPagoContextId(contexto.getMercadoPagoContextId());
        if (persistido.isEmpty()) {
            return builder
                    .estado(EstadoConsistencia.ERROR)
                    .error("No se pudo releer el contexto después de actualizar la preferencia")
                    .build();
        }
        var actual = persistido.get();
        if (!policy.esConsistente(actual, destino)) {
            return builder
                    .estado(EstadoConsistencia.ERROR)
                    .error("La preferencia no quedó actualizada en el contexto")
                    .build();
        }
        return builder
                .consistente(true)
                .actualizado(true)
                .preferenceId(actual.getPreferenceId())
                .initPoint(actual.getInitPoint())
                .fechaVencimientoDespues(actual.getFechaVencimiento())
                .importeDespues(actual.getImporte())
                .estado(exito)
                .build();
    }

    private VencimientoMercadoPago resolverDestino(ChequeraCuotaCore cuota, OffsetDateTime hoy) {
        if (cuota.vencimiento1() == null || cuota.vencimiento2() == null) {
            return null;
        }
        try {
            var destino = vencimientoResolver.seleccionar(cuota, hoy);
            return policy.destinoVigente(destino, hoy) ? destino : null;
        } catch (RuntimeException e) {
            log.warn("Consistencia MP - cuota {}: no se pudo resolver el vencimiento: {}",
                    cuota.chequeraCuotaId(), e.getMessage());
            return null;
        }
    }

    private boolean noAplica(ChequeraCuotaCore cuota) {
        return activo(cuota.pagado()) || activo(cuota.baja()) || activo(cuota.compensada());
    }

    private boolean activo(Byte flag) {
        return flag != null && flag != 0;
    }

}

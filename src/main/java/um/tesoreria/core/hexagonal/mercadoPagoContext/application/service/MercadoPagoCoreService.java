package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.exception.MercadoPagoContextException;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ChequeraCuotaCore;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaPatch;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.RenovacionMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.SanitizacionContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.VencimientoMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.ChequeraCuotaCorePort;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoPreferenceGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class MercadoPagoCoreService {

    private final ChequeraCuotaCorePort chequeraCuotaCorePort;
    private final MercadoPagoContextService mercadoPagoContextService;
    private final VencimientoMercadoPagoResolver vencimientoMercadoPagoResolver;
    private final MercadoPagoPreferenceGateway preferenceGateway;
    private final CuotaLockRegistry cuotaLockRegistry;

    @Transactional
    public List<UMPreferenceMPDto> findRenovaciones(OffsetDateTime hoy, int lookbackDias, boolean reintentos,
                                                    OffsetDateTime afterFecha, Long afterId, int size) {
        List<RenovacionMercadoPago> renovaciones = mercadoPagoContextService
                .findRenovaciones(hoy, lookbackDias, reintentos, afterFecha, afterId, size);
        return renovaciones.stream().map(this::buildRenovacionResponse).toList();
    }

    public List<SanitizacionContexto> sanitizeActiveContexts(boolean dryRun) {
        return mercadoPagoContextService.sanitizeActiveContexts(dryRun);
    }

    public MercadoPagoContext updatePreferencia(PreferenciaPatch datos, Long mercadoPagoContextId) {
        return mercadoPagoContextService.updatePreferencia(datos, mercadoPagoContextId);
    }

    private UMPreferenceMPDto buildRenovacionResponse(RenovacionMercadoPago renovacion) {
        var contexto = renovacion.contexto();
        contexto.setPreference(null);
        return UMPreferenceMPDto.builder()
                .mercadoPagoContext(contexto)
                .chequeraCuota(renovacion.chequeraCuota())
                .fechaVencimientoDestino(renovacion.fechaVencimientoDestino())
                .importeDestino(renovacion.importeDestino())
                .build();
    }

    @Transactional
    public UMPreferenceMPDto makeContextCuota(Long chequeraCuotaId) {
        return cuotaLockRegistry.withLock(chequeraCuotaId, () -> doMakeContextCuota(chequeraCuotaId));
    }

    private UMPreferenceMPDto doMakeContextCuota(Long chequeraCuotaId) {
        var today = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC);
        ChequeraCuotaCore cuota = getChequeraCuota(chequeraCuotaId);
        return buildContext(cuota, today);
    }

    public UMPreferenceMPDto makePreference(Long chequeraCuotaId) {
        return cuotaLockRegistry.withLock(chequeraCuotaId, () -> doMakePreference(chequeraCuotaId));
    }

    private UMPreferenceMPDto doMakePreference(Long chequeraCuotaId) {
        var response = doMakeContextCuota(chequeraCuotaId);
        if (response == null || response.getMercadoPagoContext() == null) {
            return response;
        }
        var context = response.getMercadoPagoContext();
        boolean needsPreference = context.getPreferenceId() == null || context.getChanged() == 1;
        if (!needsPreference) {
            return response;
        }
        var preference = preferenceGateway.createPreference(response);
        if (preference != null) {
            context.setPreferenceId(preference.preferenceId());
            context.setInitPoint(preference.initPoint());
            context.setPreference(preference.preference());
            context.setLastVencimientoUpdated(OffsetDateTime.now(ZoneOffset.UTC));
            context.setChanged((byte) 0);
        }
        return response;
    }

    @Transactional
    public List<UMPreferenceMPDto> makeContextsChequera(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer alternativaId) {
        var today = LocalDate.now().atStartOfDay().atOffset(ZoneOffset.UTC);
        List<ChequeraCuotaCore> pendientes = chequeraCuotaCorePort.findPendientes(facultadId,
                tipoChequeraId, chequeraSerieId, alternativaId);
        List<UMPreferenceMPDto> result = new ArrayList<>();
        for (var cuota : pendientes) {
            if (cuota == null) {
                continue;
            }
            var response = cuotaLockRegistry.withLock(cuota.chequeraCuotaId(),
                    () -> buildContext(cuota, today));
            if (response != null) {
                result.add(response);
            }
        }
        return result;
    }

    @Transactional
    public List<MercadoPagoContext> updateContexts(List<MercadoPagoContext> contexts) {
        return mercadoPagoContextService.saveAll(contexts);
    }

    private UMPreferenceMPDto buildContext(ChequeraCuotaCore cuota, OffsetDateTime today) {
        if (cuota == null || !isCuotaAvailable(cuota)) {
            return null;
        }
        var vencimiento = determineVencimientoMP(cuota, today);
        log.debug("Vencimiento -> Fecha: {}, Importe: {}", vencimiento.fechaVencimiento().toLocalDate()
                .format(DateTimeFormatter.ISO_LOCAL_DATE), vencimiento.importe());
        if (vencimiento.importe().compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        if (vencimiento.fechaVencimiento().isBefore(today)) {
            return null;
        }
        MercadoPagoContext mercadoPagoContext = findExistingContext(cuota.chequeraCuotaId());
        mercadoPagoContext = createOrUpdateContext(mercadoPagoContext, cuota.chequeraCuotaId(), vencimiento);
        return buildResponse(mercadoPagoContext, cuota.raw());
    }

    private boolean isCuotaAvailable(ChequeraCuotaCore cuota) {
        return Byte.valueOf((byte) 0).equals(cuota.pagado())
                && Byte.valueOf((byte) 0).equals(cuota.baja())
                && Byte.valueOf((byte) 0).equals(cuota.compensada());
    }

    private MercadoPagoContext findExistingContext(Long chequeraCuotaId) {
        try {
            return mercadoPagoContextService.findActiveByChequeraCuotaId(chequeraCuotaId);
        } catch (MercadoPagoContextException e) {
            log.debug("MercadoPagoContext Error -> {}", e.getMessage());
            return null;
        }
    }

    private MercadoPagoContext createOrUpdateContext(MercadoPagoContext mercadoPagoContext,
                                                     Long chequeraCuotaId, VencimientoMercadoPago vencimiento) {
        if (mercadoPagoContext == null) {
            return mercadoPagoContextService.add(MercadoPagoContext.builder()
                    .chequeraCuotaId(chequeraCuotaId)
                    .fechaVencimiento(vencimiento.fechaVencimiento())
                    .importe(vencimiento.importe())
                    .importePagado(BigDecimal.ZERO)
                    .activo((byte) 1)
                    .changed((byte) 0)
                    .build());
        }
        if (mercadoPagoContext.getFechaVencimiento().isEqual(vencimiento.fechaVencimiento())
                && mercadoPagoContext.getImporte().compareTo(vencimiento.importe()) == 0) {
            return mercadoPagoContext;
        }
        mercadoPagoContext.setFechaVencimiento(vencimiento.fechaVencimiento());
        mercadoPagoContext.setImporte(vencimiento.importe());
        mercadoPagoContext.setChanged((byte) 1);
        mercadoPagoContext.setLastVencimientoUpdated(OffsetDateTime.now(ZoneOffset.UTC));
        return mercadoPagoContextService.update(mercadoPagoContext, mercadoPagoContext.getMercadoPagoContextId());
    }

    private UMPreferenceMPDto buildResponse(MercadoPagoContext context, Object chequeraCuota) {
        return UMPreferenceMPDto.builder()
                .mercadoPagoContext(context)
                .chequeraCuota(chequeraCuota)
                .build();
    }

    private ChequeraCuotaCore getChequeraCuota(Long id) {
        try {
            return chequeraCuotaCorePort.findById(id).orElse(null);
        } catch (RuntimeException e) {
            log.debug("ChequeraCuota Error -> {}", e.getMessage());
            return null;
        }
    }

    private VencimientoMercadoPago determineVencimientoMP(ChequeraCuotaCore cuota, OffsetDateTime today) {
        return vencimientoMercadoPagoResolver.seleccionar(cuota, today);
    }

    public MercadoPagoContext updateContext(MercadoPagoContext mercadoPagoContext, Long mercadoPagoContextId) {
        return mercadoPagoContextService.update(mercadoPagoContext, mercadoPagoContextId);
    }

    public MercadoPagoContext findContextByMercadoPagoContextId(Long mercadoPagoContextId) {
        return mercadoPagoContextService.findByMercadoPagoContextId(mercadoPagoContextId);
    }

    @Transactional
    public MercadoPagoContext createContextVacante(UUID reservaVacanteId, OffsetDateTime vencimiento,
                                                   BigDecimal importe) {
        MercadoPagoContext mercadoPagoContext = MercadoPagoContext.builder()
                .reservaVacanteId(reservaVacanteId)
                .fechaVencimiento(vencimiento)
                .importe(importe)
                .changed((byte) 0)
                .activo((byte) 1)
                .build();
        return mercadoPagoContextService.add(mercadoPagoContext);
    }
}

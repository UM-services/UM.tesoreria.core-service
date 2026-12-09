package um.tesoreria.core.hexagonal.mercadoPagoContext.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ResumenSweepPreferencias;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;

/**
 * Barrido diario de preferencias pendientes.
 *
 * <p>Consume la cola {@code changed=1} que deja la P.A. (o cualquier proceso que marque un
 * contexto), verifica la consistencia y actualiza o crea la preferencia conservando el
 * {@code init_point} cuando ya existe. Es idempotente: lo exitoso queda {@code changed=0} y no se
 * vuelve a seleccionar; lo fallido permanece en la cola para la próxima corrida.</p>
 *
 * <p>Una sola corrida por instancia (semáforo), con página keyset, throttle, máximo por corrida,
 * presupuesto de tiempo y corte por errores consecutivos.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PreferenciasPendientesSweepService {

    private static final Set<EstadoConsistencia> ERROR_TRANSITORIO = Set.of(EstadoConsistencia.ERROR);

    private final MercadoPagoContextRepository contextoRepository;
    private final VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;
    private final PreferenciasPendientesProperties properties;
    private final Semaphore slot = new Semaphore(1);

    public long pendientes() {
        return contextoRepository.countPendientesCambio();
    }

    public ResumenSweepPreferencias ejecutar(boolean dryRun) {
        if (!slot.tryAcquire()) {
            log.info("Barrido de preferencias: ya hay una corrida en curso; se omite");
            return new ResumenSweepPreferencias(dryRun, 0, 0, 0, 0, 0, 0, "EN_CURSO", 0);
        }
        try {
            return doEjecutar(dryRun);
        } finally {
            slot.release();
        }
    }

    private ResumenSweepPreferencias doEjecutar(boolean dryRun) {
        long inicio = System.nanoTime();
        long cursor = 0L;
        int procesadas = 0;
        int creadas = 0;
        int actualizadas = 0;
        int consistentes = 0;
        int omitidas = 0;
        int errores = 0;
        int erroresConsecutivos = 0;
        String motivoCorte = "FIN";

        while (true) {
            List<MercadoPagoContext> pagina =
                    contextoRepository.findPendientesCambio(cursor, properties.getPageSize());
            if (pagina.isEmpty()) {
                break;
            }
            for (var contexto : pagina) {
                cursor = contexto.getMercadoPagoContextId();
                if (limiteAlcanzado(procesadas, inicio)) {
                    motivoCorte = procesadas >= properties.getMaxPorCorrida() ? "MAXIMO" : "TIEMPO";
                    break;
                }

                ConsistenciaContexto resultado;
                try {
                    resultado = verificarConsistenciaCuotaUseCase.verificar(
                            contexto.getChequeraCuotaId(), dryRun, true);
                } catch (RuntimeException e) {
                    log.warn("Barrido de preferencias: falló la cuota {}: {}",
                            contexto.getChequeraCuotaId(), e.getMessage());
                    resultado = null;
                }

                procesadas++;
                if (resultado == null) {
                    errores++;
                    if (++erroresConsecutivos >= properties.getMaxErroresConsecutivos()) {
                        motivoCorte = "ERRORES";
                        break;
                    }
                } else {
                    switch (resultado.getEstado()) {
                        case CREADO -> creadas++;
                        case ACTUALIZADO -> actualizadas++;
                        case CONSISTENTE -> consistentes++;
                        case ERROR, PREFERENCIA_NO_ENCONTRADA -> errores++;
                        default -> omitidas++;
                    }
                    // El corte por errores consecutivos es solo para fallas transitorias
                    // (excepciones/timeouts). Una preferencia inexistente en MP es un problema
                    // permanente de ese link: suma al total de errores pero no frena la corrida.
                    if (ERROR_TRANSITORIO.contains(resultado.getEstado())) {
                        if (++erroresConsecutivos >= properties.getMaxErroresConsecutivos()) {
                            motivoCorte = "ERRORES";
                            break;
                        }
                    } else {
                        erroresConsecutivos = 0;
                    }
                }

                if (!dormir()) {
                    motivoCorte = "INTERRUMPIDO";
                    break;
                }
            }
            if (!"FIN".equals(motivoCorte) || pagina.size() < properties.getPageSize()) {
                break;
            }
        }

        long duracionMs = (System.nanoTime() - inicio) / 1_000_000;
        var resumen = new ResumenSweepPreferencias(dryRun, procesadas, creadas, actualizadas,
                consistentes, omitidas, errores, motivoCorte, duracionMs);
        log.info("Barrido de preferencias finalizado -> {}", resumen);
        return resumen;
    }

    private boolean limiteAlcanzado(int procesadas, long inicio) {
        if (properties.getMaxPorCorrida() > 0 && procesadas >= properties.getMaxPorCorrida()) {
            return true;
        }
        return properties.getTimeoutMs() > 0
                && (System.nanoTime() - inicio) / 1_000_000 >= properties.getTimeoutMs();
    }

    private boolean dormir() {
        if (properties.getThrottleMs() <= 0) {
            return true;
        }
        try {
            Thread.sleep(properties.getThrottleMs());
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

}

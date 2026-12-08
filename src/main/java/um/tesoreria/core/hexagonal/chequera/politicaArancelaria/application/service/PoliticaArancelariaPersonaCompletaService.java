package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaPersonaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaResultado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.AplicarPoliticaPersonaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.ConsistenciaContexto;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.EstadoConsistencia;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.VerificarConsistenciaCuotaUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Orquesta la P.A. de una persona y, después del commit, verifica y actualiza las preferencias de
 * Mercado Pago de las cuotas afectadas.
 *
 * <p>No es transaccional a propósito: {@code personaUseCase.procesar(...)} commitea al volver y
 * recién ahí se llama a Mercado Pago; el {@code PUT} nunca corre dentro de la transacción de la
 * cuota. Un fallo de una preferencia no revierte la P.A.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaPersonaCompletaService {

    private final AplicarPoliticaPersonaUseCase personaUseCase;
    private final VerificarConsistenciaCuotaUseCase verificarConsistenciaCuotaUseCase;
    private final PoliticaArancelariaPersonaProperties properties;

    public PoliticaArancelariaPersonaCompleta procesar(BigDecimal personaId, Integer documentoId,
                                                       PoliticaArancelariaContexto contexto) {
        PoliticaArancelariaPersonaResultado resultado = personaUseCase.procesar(personaId, documentoId, contexto);
        if (contexto.dryRun()) {
            return new PoliticaArancelariaPersonaCompleta(resultado, List.of(), 0);
        }

        List<Long> cuotaIds = resultado.getDetalles().stream()
                .filter(detalle -> detalle.getEstado() == PoliticaArancelariaTareaEstado.OK)
                .map(PoliticaArancelariaResultado::getChequeraCuotaId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cuotaIds.isEmpty()) {
            return new PoliticaArancelariaPersonaCompleta(resultado, List.of(), 0);
        }

        long inicio = System.nanoTime();
        long limiteMs = properties.getPreferenciasTimeoutMs();
        List<ConsistenciaContexto> preferencias = new ArrayList<>(cuotaIds.size());
        int omitidasPorTiempo = 0;

        for (int index = 0; index < cuotaIds.size(); index++) {
            if (presupuestoAgotado(inicio, limiteMs)) {
                omitidasPorTiempo = cuotaIds.size() - index;
                log.warn("P.A. persona {}: presupuesto de preferencias agotado ({} ms); "
                        + "{} cuota(s) sin procesar", personaId, limiteMs, omitidasPorTiempo);
                break;
            }
            Long chequeraCuotaId = cuotaIds.get(index);
            try {
                preferencias.add(verificarConsistenciaCuotaUseCase.verificar(chequeraCuotaId, false));
            } catch (RuntimeException e) {
                log.warn("P.A. persona {}: la cuota {} falló al verificar la preferencia: {}",
                        personaId, chequeraCuotaId, e.getMessage());
                preferencias.add(ConsistenciaContexto.builder()
                        .chequeraCuotaId(chequeraCuotaId)
                        .estado(EstadoConsistencia.ERROR)
                        .error(e.getMessage())
                        .build());
            }
        }

        return new PoliticaArancelariaPersonaCompleta(resultado, preferencias, omitidasPorTiempo);
    }

    private boolean presupuestoAgotado(long inicio, long limiteMs) {
        return limiteMs > 0 && (System.nanoTime() - inicio) / 1_000_000 >= limiteMs;
    }

}

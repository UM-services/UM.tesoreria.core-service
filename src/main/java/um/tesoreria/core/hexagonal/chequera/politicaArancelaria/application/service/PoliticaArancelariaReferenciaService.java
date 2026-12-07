package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.application.service.LectivoCuotaService;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resuelve la cuota de referencia del lectivo corriente para la P.A. automática.
 *
 * <p>Trabaja sobre el diseño ({@code lectivo_cuota}) y cachea por facultad/lectivo/tipo para no
 * repetir la lectura en cada persona. No persiste nada: la referencia se usa sólo para calcular.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PoliticaArancelariaReferenciaService {

    private static final int PRODUCTO_ARANCEL = 3;

    private final LectivoCuotaService lectivoCuotaService;
    private final Map<String, List<LectivoCuota>> cache = new ConcurrentHashMap<>();

    /** Diseño actual del mismo producto y alternativa. */
    public Optional<LectivoCuota> mismoProducto(Integer facultadId, Integer lectivoId,
                                                Integer tipoChequeraId, Integer productoId,
                                                Integer alternativaId, LocalDate hoy) {
        return diseno(facultadId, lectivoId, tipoChequeraId).stream()
                .filter(c -> Objects.equals(c.getProductoId(), productoId))
                .filter(c -> Objects.equals(c.getAlternativaId(), alternativaId))
                .filter(c -> esActual(c.getVencimiento1(), c.getVencimiento2(), hoy))
                .min(comparador());
    }

    /** Diseño actual de Arancel (producto 3) para la regla Matrícula → Arancel. */
    public Optional<LectivoCuota> arancel(Integer facultadId, Integer lectivoId,
                                          Integer tipoChequeraId, Integer alternativaId, LocalDate hoy) {
        return diseno(facultadId, lectivoId, tipoChequeraId).stream()
                .filter(c -> Objects.equals(c.getProductoId(), PRODUCTO_ARANCEL))
                .filter(c -> Objects.equals(c.getAlternativaId(), alternativaId))
                .filter(c -> esActual(c.getVencimiento1(), c.getVencimiento2(), hoy))
                .min(comparador());
    }

    public void invalidar() {
        cache.clear();
    }

    private List<LectivoCuota> diseno(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        String key = facultadId + "-" + lectivoId + "-" + tipoChequeraId;
        return cache.computeIfAbsent(key, ignored ->
                lectivoCuotaService.findAllByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId));
    }

    /** Criterio legacy del diseño: primer vencimiento futuro o segundo vencimiento no vencido. */
    private boolean esActual(OffsetDateTime vencimiento1, OffsetDateTime vencimiento2, LocalDate hoy) {
        return (vencimiento1 != null && vencimiento1.toLocalDate().isAfter(hoy))
                || (vencimiento2 != null && !vencimiento2.toLocalDate().isBefore(hoy));
    }

    private Comparator<LectivoCuota> comparador() {
        return Comparator
                .comparing(LectivoCuota::getVencimiento1, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(LectivoCuota::getCuotaId, Comparator.nullsLast(Comparator.naturalOrder()));
    }
}

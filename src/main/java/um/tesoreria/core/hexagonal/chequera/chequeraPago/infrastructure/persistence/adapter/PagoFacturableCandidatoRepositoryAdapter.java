package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.PagoFacturableCandidatoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieClavesUseCase;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consulta liviana de IDs de pagos candidatos sobre la entidad propia de chequeraPago. Conserva
 * los inner joins a cuota y la validación de persona/documento de la serie; la serie se resuelve
 * por su puerto público para no depender de entidades de otros slices.
 */
@Component
@RequiredArgsConstructor
public class PagoFacturableCandidatoRepositoryAdapter implements PagoFacturableCandidatoRepository {

    private final GetChequeraSerieClavesUseCase getChequeraSerieClavesUseCase;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        int objetivo = Math.max(1, limite);
        int tamanoLote = Math.max(objetivo, 200);
        List<Long> seleccionados = new ArrayList<>();
        Map<String, Boolean> serieValidaCache = new HashMap<>();
        Long cursor = afterId;
        while (seleccionados.size() < objetivo) {
            List<Candidato> lote = buscarCandidatos(desde, hasta, tipoPagoMinimo, cursor, tamanoLote);
            if (lote.isEmpty()) {
                break;
            }
            for (Candidato candidato : lote) {
                if (esSerieValida(candidato, serieValidaCache)) {
                    seleccionados.add(candidato.chequeraPagoId());
                    if (seleccionados.size() >= objetivo) {
                        break;
                    }
                }
            }
            if (lote.size() < tamanoLote) {
                break;
            }
            Long ultimo = lote.get(lote.size() - 1).chequeraPagoId();
            if (ultimo == null || (cursor != null && ultimo <= cursor)) {
                break;
            }
            cursor = ultimo;
        }
        return seleccionados;
    }

    private List<Candidato> buscarCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                             Long afterId, int limite) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraPagoEntity> pago = query.from(ChequeraPagoEntity.class);
        Join<ChequeraPagoEntity, Object> cuota = pago.join("chequeraCuota", JoinType.INNER);

        query.multiselect(
                pago.get("chequeraPagoId").alias("chequeraPagoId"),
                cuota.get("facultadId").alias("facultadId"),
                cuota.get("tipoChequeraId").alias("tipoChequeraId"),
                cuota.get("chequeraSerieId").alias("chequeraSerieId"));

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.greaterThan(pago.get("tipoPagoId"), tipoPagoMinimo));
        if (desde != null) {
            predicates.add(cb.greaterThanOrEqualTo(pago.get("fecha"), desde));
        }
        if (hasta != null) {
            predicates.add(cb.lessThan(pago.get("fecha"), hasta));
        }
        if (afterId != null) {
            predicates.add(cb.greaterThan(pago.get("chequeraPagoId"), afterId));
        }

        query.where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(pago.get("chequeraPagoId")));

        TypedQuery<Tuple> typedQuery = entityManager.createQuery(query);
        typedQuery.setMaxResults(Math.max(1, limite));
        return typedQuery.getResultList().stream()
                .map(row -> new Candidato(
                        row.get("chequeraPagoId", Long.class),
                        row.get("facultadId", Integer.class),
                        row.get("tipoChequeraId", Integer.class),
                        row.get("chequeraSerieId", Long.class)))
                .toList();
    }

    private boolean esSerieValida(Candidato candidato, Map<String, Boolean> cache) {
        if (candidato.facultadId() == null || candidato.tipoChequeraId() == null || candidato.chequeraSerieId() == null) {
            return false;
        }
        String key = candidato.facultadId() + "-" + candidato.tipoChequeraId() + "-" + candidato.chequeraSerieId();
        return cache.computeIfAbsent(key, k -> getChequeraSerieClavesUseCase
                .tienePersonaYDocumento(candidato.facultadId(), candidato.tipoChequeraId(),
                        candidato.chequeraSerieId()));
    }

    private record Candidato(Long chequeraPagoId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
    }
}

package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.PagoFacturableCandidatoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Consulta liviana de IDs de pagos candidatos sobre la entidad propia de chequeraPago. Conserva
 * los inner joins a cuota/serie/persona del criterio histórico sin importar entidades de otros
 * slices; las exclusiones de factura y cola de trabajos las aplica el consumidor con sus propios
 * repositorios.
 */
@Component
public class PagoFacturableCandidatoRepositoryAdapter implements PagoFacturableCandidatoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<ChequeraPagoEntity> pago = query.from(ChequeraPagoEntity.class);

        var cuota = pago.join("chequeraCuota", JoinType.INNER);
        var serie = cuota.join("chequeraSerie", JoinType.INNER);
        serie.join("persona", JoinType.INNER);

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

        query.select(pago.get("chequeraPagoId"))
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(pago.get("chequeraPagoId")));

        TypedQuery<Long> typedQuery = entityManager.createQuery(query);
        typedQuery.setMaxResults(Math.max(1, limite));
        return typedQuery.getResultList();
    }
}

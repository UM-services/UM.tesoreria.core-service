package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.TrabajoFacturacionEntity;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.tesoreria.core.model.FacturacionElectronica;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Consulta liviana de IDs de pagos candidatos: no carga entidades ni asociaciones y excluye en
 * base los ya facturados y los que ya tienen trabajo de facturación.
 */
@Repository
public class PagoFacturableCriteriaRepositoryImpl implements PagoFacturableCriteriaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo,
                                     Long afterId, int limite) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<ChequeraPagoEntity> pago = query.from(ChequeraPagoEntity.class);

        Join<ChequeraPagoEntity, ChequeraCuotaEntity> cuota = pago.join("chequeraCuota", JoinType.INNER);
        Join<ChequeraCuotaEntity, ChequeraSerieEntity> serie = cuota.join("chequeraSerie", JoinType.INNER);
        serie.join("persona", JoinType.INNER);

        Subquery<Long> facturada = query.subquery(Long.class);
        Root<FacturacionElectronica> factura = facturada.from(FacturacionElectronica.class);
        facturada.select(factura.get("facturacionElectronicaId"))
                .where(cb.equal(factura.get("chequeraPagoId"), pago.get("chequeraPagoId")));

        Subquery<Long> enCola = query.subquery(Long.class);
        Root<TrabajoFacturacionEntity> trabajo = enCola.from(TrabajoFacturacionEntity.class);
        enCola.select(trabajo.get("trabajoId"))
                .where(cb.equal(trabajo.get("chequeraPagoId"), pago.get("chequeraPagoId")));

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
        predicates.add(cb.not(cb.exists(facturada)));
        predicates.add(cb.not(cb.exists(enCola)));

        query.select(pago.get("chequeraPagoId"))
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(pago.get("chequeraPagoId")));

        TypedQuery<Long> typedQuery = entityManager.createQuery(query);
        typedQuery.setMaxResults(Math.max(1, limite));
        return typedQuery.getResultList();
    }
}

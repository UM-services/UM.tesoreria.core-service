package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.entity.EnvioFacturacionEntity;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class EnvioFacturacionCriteriaRepositoryImpl implements EnvioFacturacionCriteriaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Long> findReclamables(int limite, OffsetDateTime ahora) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<EnvioFacturacionEntity> root = query.from(EnvioFacturacionEntity.class);
        Path<EstadoEnvioFacturacion> estado = root.get("estado");

        Predicate enviandoVencido = cb.and(
                cb.equal(estado, EstadoEnvioFacturacion.ENVIANDO),
                cb.or(
                        cb.isNull(root.get("leaseHasta")),
                        cb.lessThanOrEqualTo(root.get("leaseHasta"), ahora)));

        Predicate reintento = cb.or(
                cb.equal(estado, EstadoEnvioFacturacion.PENDIENTE),
                cb.equal(estado, EstadoEnvioFacturacion.ERROR_TRANSITORIO));
        Predicate proximoIntento = cb.or(
                cb.isNull(root.get("proximoIntento")),
                cb.lessThanOrEqualTo(root.get("proximoIntento"), ahora));

        query.select(root.get("facturacionElectronicaId"))
                .where(cb.or(enviandoVencido, cb.and(reintento, proximoIntento)))
                .orderBy(cb.desc(root.get("prioridad")), cb.asc(root.get("facturacionElectronicaId")));

        TypedQuery<Long> typedQuery = entityManager.createQuery(query);
        typedQuery.setMaxResults(Math.max(1, limite));
        return typedQuery.getResultList();
    }
}

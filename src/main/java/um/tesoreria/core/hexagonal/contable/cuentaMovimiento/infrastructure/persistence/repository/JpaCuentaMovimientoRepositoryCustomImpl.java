package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ClaveMovimientoContable;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoEntity;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Repository
public class JpaCuentaMovimientoRepositoryCustomImpl implements JpaCuentaMovimientoRepositoryCustom {

    private final EntityManager entityManager;

    public JpaCuentaMovimientoRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Set<ClaveMovimientoContable> findClavesDesde(OffsetDateTime fechaContableDesde) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<CuentaMovimientoEntity> root = query.from(CuentaMovimientoEntity.class);
        query.distinct(true);
        query.multiselect(
                root.get("fechaContable").alias("fechaContable"),
                root.get("ordenContable").alias("ordenContable"));
        query.where(cb.greaterThanOrEqualTo(root.get("fechaContable"), fechaContableDesde));
        Set<ClaveMovimientoContable> keys = new HashSet<>();
        for (Tuple row : entityManager.createQuery(query).getResultList()) {
            keys.add(new ClaveMovimientoContable(
                    row.get("fechaContable", OffsetDateTime.class),
                    row.get("ordenContable", Integer.class)));
        }
        return keys;
    }

}

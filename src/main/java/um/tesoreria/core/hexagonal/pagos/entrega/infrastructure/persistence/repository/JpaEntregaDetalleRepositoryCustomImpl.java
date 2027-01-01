package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.entity.EntregaDetalleEntity;
import um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.entity.EntregaEntity;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class JpaEntregaDetalleRepositoryCustomImpl implements JpaEntregaDetalleRepositoryCustom {

    private final EntityManager entityManager;

    public JpaEntregaDetalleRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<EntregaAjusteCosto> findAjusteCostoByFechaContableGreaterThanEqual(OffsetDateTime fechaContableDesde) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<EntregaDetalleEntity> detalle = query.from(EntregaDetalleEntity.class);
        Root<EntregaEntity> entrega = query.from(EntregaEntity.class);
        query.multiselect(
                detalle.get("proveedorArticuloId").alias("proveedorArticuloId"),
                entrega.get("fechaContable").alias("fechaContable"),
                entrega.get("ordenContable").alias("ordenContable"));
        query.where(
                cb.equal(detalle.get("entregaId"), entrega.get("entregaId")),
                cb.isNotNull(detalle.get("proveedorArticuloId")),
                cb.greaterThanOrEqualTo(entrega.get("fechaContable"), fechaContableDesde),
                cb.equal(entrega.get("anulada"), (byte) 0));
        List<Tuple> rows = entityManager.createQuery(query).getResultList();
        return rows.stream()
                .map(row -> new EntregaAjusteCosto(
                        row.get("proveedorArticuloId", Long.class),
                        row.get("fechaContable", OffsetDateTime.class),
                        row.get("ordenContable", Integer.class)))
                .toList();
    }

}

package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JpaProveedorMovimientoRepositoryCustomImpl implements JpaProveedorMovimientoRepositoryCustom {

    private final EntityManager entityManager;

    public JpaProveedorMovimientoRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<FacturaPendienteMovimiento> findForFacturaPendiente(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ProveedorMovimientoEntity> root = query.from(ProveedorMovimientoEntity.class);
        query.multiselect(
                root.get("proveedorMovimientoId").alias("proveedorMovimientoId"),
                root.get("proveedorId").alias("proveedorId"),
                root.get("comprobanteId").alias("comprobanteId"),
                root.get("fechaComprobante").alias("fechaComprobante"),
                root.get("fechaVencimiento").alias("fechaVencimiento"),
                root.get("concepto").alias("concepto"),
                root.get("prefijo").alias("prefijo"),
                root.get("numeroComprobante").alias("numeroComprobante"),
                root.get("importe").alias("importe"));
        query.where(
                cb.between(root.get("fechaComprobante"), fechaDesde, fechaHasta),
                cb.notEqual(root.get("comprobanteId"), 6));
        List<Tuple> rows = entityManager.createQuery(query).getResultList();
        return rows.stream()
                .map(row -> new FacturaPendienteMovimiento(
                        row.get("proveedorMovimientoId", Long.class),
                        row.get("proveedorId", Integer.class),
                        row.get("comprobanteId", Integer.class),
                        row.get("fechaComprobante", OffsetDateTime.class),
                        row.get("fechaVencimiento", OffsetDateTime.class),
                        row.get("concepto", String.class),
                        row.get("prefijo", Integer.class),
                        row.get("numeroComprobante", Long.class),
                        row.get("importe", java.math.BigDecimal.class)))
                .toList();
    }

    @Override
    public Map<Long, OffsetDateTime> findFechasComprobanteDesde(OffsetDateTime fechaDesde) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ProveedorMovimientoEntity> root = query.from(ProveedorMovimientoEntity.class);
        query.multiselect(
                root.get("proveedorMovimientoId").alias("proveedorMovimientoId"),
                root.get("fechaComprobante").alias("fechaComprobante"));
        query.where(cb.greaterThanOrEqualTo(root.get("fechaComprobante"), fechaDesde));
        Map<Long, OffsetDateTime> fechas = new HashMap<>();
        for (Tuple row : entityManager.createQuery(query).getResultList()) {
            fechas.put(row.get("proveedorMovimientoId", Long.class),
                    row.get("fechaComprobante", OffsetDateTime.class));
        }
        return fechas;
    }

}

package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.FacturaPendienteMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class JpaProveedorMovimientoRepositoryCustomImpl implements JpaProveedorMovimientoRepositoryCustom {

    private static final Integer COMPROBANTE_ORDEN_PAGO = 6;
    private static final char ESCAPE_LIKE = '!';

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

    @Override
    public List<Long> findOrdenPagoIds(OffsetDateTime fechaDesde,
                                       OffsetDateTime fechaHasta,
                                       OffsetDateTime desde,
                                       OffsetDateTime hastaExclusivo,
                                       Integer geograficaId,
                                       Integer proveedorId) {
        if (fechaDesde == null || fechaHasta == null) {
            return List.of();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<ProveedorMovimientoEntity> root = query.from(ProveedorMovimientoEntity.class);
        query.select(root.get("proveedorMovimientoId"));
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("comprobanteId"), COMPROBANTE_ORDEN_PAGO));
        predicates.add(cb.between(root.get("fechaComprobante"), fechaDesde, fechaHasta));
        if (geograficaId != null) {
            predicates.add(cb.equal(root.get("geograficaId"), geograficaId));
        }
        if (proveedorId != null) {
            predicates.add(cb.equal(root.get("proveedorId"), proveedorId));
        }
        if (desde != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("fechaComprobante"), desde));
        }
        if (hastaExclusivo != null) {
            predicates.add(cb.lessThan(root.get("fechaComprobante"), hastaExclusivo));
        }
        query.where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<ProveedorMovimientoOrdenPago> findOrdenesPago(List<Long> proveedorMovimientoIds,
                                                              String texto,
                                                              List<Long> idsPorTitular) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ProveedorMovimientoEntity> root = query.from(ProveedorMovimientoEntity.class);
        query.multiselect(
                root.get("proveedorMovimientoId").alias("proveedorMovimientoId"),
                root.get("prefijo").alias("prefijo"),
                root.get("numeroComprobante").alias("numeroComprobante"),
                root.get("proveedorId").alias("proveedorId"),
                root.get("nombreBeneficiario").alias("nombreBeneficiario"),
                root.get("concepto").alias("concepto"),
                root.get("fechaComprobante").alias("fechaComprobante"),
                root.get("importe").alias("importe"),
                root.get("fechaAnulacion").alias("fechaAnulacion"),
                root.get("geograficaId").alias("geograficaId"));
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("comprobanteId"), COMPROBANTE_ORDEN_PAGO));
        predicates.add(root.get("proveedorMovimientoId").in(proveedorMovimientoIds));
        if (texto != null) {
            String patron = "%" + escapeLike(texto) + "%";
            List<Predicate> coincidencias = new ArrayList<>();
            coincidencias.add(cb.like(root.get("nombreBeneficiario"), patron, ESCAPE_LIKE));
            coincidencias.add(cb.like(root.get("concepto"), patron, ESCAPE_LIKE));
            if (idsPorTitular != null && !idsPorTitular.isEmpty()) {
                coincidencias.add(root.get("proveedorMovimientoId").in(idsPorTitular));
            }
            predicates.add(cb.or(coincidencias.toArray(Predicate[]::new)));
        }
        query.where(predicates.toArray(Predicate[]::new));
        query.orderBy(cb.desc(root.get("numeroComprobante")), cb.desc(root.get("proveedorMovimientoId")));
        return entityManager.createQuery(query).getResultList().stream()
                .map(row -> new ProveedorMovimientoOrdenPago(
                        row.get("proveedorMovimientoId", Long.class),
                        row.get("prefijo", Integer.class),
                        row.get("numeroComprobante", Long.class),
                        row.get("proveedorId", Integer.class),
                        row.get("nombreBeneficiario", String.class),
                        row.get("concepto", String.class),
                        row.get("fechaComprobante", OffsetDateTime.class),
                        row.get("importe", java.math.BigDecimal.class),
                        row.get("fechaAnulacion", OffsetDateTime.class),
                        row.get("geograficaId", Integer.class)))
                .toList();
    }

    private static String escapeLike(String texto) {
        return texto.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

}

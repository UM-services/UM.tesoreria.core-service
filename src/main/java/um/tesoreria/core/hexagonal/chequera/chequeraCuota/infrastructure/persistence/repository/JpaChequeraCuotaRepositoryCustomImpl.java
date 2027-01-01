package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Repository
public class JpaChequeraCuotaRepositoryCustomImpl implements JpaChequeraCuotaRepositoryCustom {

    private final EntityManager entityManager;

    public JpaChequeraCuotaRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<CuotaPeriodo> findCuotaPeriodosByClaves(List<ChequeraCuotaSerieClave> claves) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        Map<Periodo, Long> cantidades = new java.util.TreeMap<>();
        List<Long> chequeraIds = claves.stream()
                .map(ChequeraCuotaSerieClave::chequeraId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        for (int inicio = 0; inicio < chequeraIds.size(); inicio += CLAVES_CHUNK) {
            List<Long> chunk = chequeraIds.subList(inicio, Math.min(inicio + CLAVES_CHUNK, chequeraIds.size()));
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Tuple> query = cb.createTupleQuery();
            Root<ChequeraCuotaEntity> cuota = query.from(ChequeraCuotaEntity.class);
            Expression<Integer> mes = cuota.get("mes");
            Expression<Integer> anho = cuota.get("anho");
            query.multiselect(mes.alias("mes"), anho.alias("anho"), cb.count(cuota).alias("cantidad"));
            query.where(
                    cb.greaterThan(cuota.<BigDecimal>get("importe1"), BigDecimal.ZERO),
                    cuota.get("chequeraId").in(chunk));
            query.groupBy(mes, anho);
            for (Tuple row : entityManager.createQuery(query).getResultList()) {
                cantidades.merge(new Periodo(
                                row.get("anho", Integer.class) == null ? 0 : row.get("anho", Integer.class),
                                row.get("mes", Integer.class) == null ? 0 : row.get("mes", Integer.class)),
                        row.get("cantidad", Long.class), Long::sum);
            }
        }

        List<ChequeraCuotaSerieClave> sinChequeraId = claves.stream()
                .filter(Objects::nonNull)
                .filter(c -> c.chequeraId() == null)
                .toList();
        if (!sinChequeraId.isEmpty()) {
            CriteriaBuilder cbSinId = entityManager.getCriteriaBuilder();
            CriteriaQuery<Tuple> querySinId = cbSinId.createTupleQuery();
            Root<ChequeraCuotaEntity> cuotaSinId = querySinId.from(ChequeraCuotaEntity.class);
            Expression<Integer> mes = cuotaSinId.get("mes");
            Expression<Integer> anho = cuotaSinId.get("anho");
            querySinId.multiselect(mes.alias("mes"), anho.alias("anho"), cbSinId.count(cuotaSinId).alias("cantidad"));
            querySinId.where(
                    cbSinId.greaterThan(cuotaSinId.<BigDecimal>get("importe1"), BigDecimal.ZERO),
                    cbSinId.isNotNull(cuotaSinId.get("chequeraId")),
                    predicadoTriples(cbSinId, cuotaSinId, sinChequeraId));
            querySinId.groupBy(mes, anho);
            for (Tuple row : entityManager.createQuery(querySinId).getResultList()) {
                cantidades.merge(new Periodo(
                                row.get("anho", Integer.class) == null ? 0 : row.get("anho", Integer.class),
                                row.get("mes", Integer.class) == null ? 0 : row.get("mes", Integer.class)),
                        row.get("cantidad", Long.class), Long::sum);
            }
        }

        return cantidades.entrySet().stream()
                .map(e -> new CuotaPeriodo(e.getKey().mes(), e.getKey().anho(), e.getValue()))
                .toList();
    }

    @Override
    public List<ChequeraCuotaDeudaPersona> findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds) {
        if (chequeraSerieIds == null || chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraCuotaEntity> cuota = query.from(ChequeraCuotaEntity.class);

        query.multiselect(
                cuota.get("chequeraCuotaId").alias("chequeraCuotaId"),
                cuota.get("facultadId").alias("facultadId"),
                cuota.get("tipoChequeraId").alias("tipoChequeraId"),
                cuota.get("chequeraSerieId").alias("chequeraSerieId"),
                cuota.get("productoId").alias("productoId"),
                cuota.get("alternativaId").alias("alternativaId"),
                cuota.get("cuotaId").alias("cuotaId"),
                cuota.get("mes").alias("mes"),
                cuota.get("anho").alias("anho"),
                cuota.get("vencimiento1").alias("vencimiento1"),
                cuota.get("importe1").alias("importe1"),
                cuota.get("pagado").alias("pagado"),
                cuota.get("baja").alias("baja"),
                cuota.get("compensada").alias("compensada"));
        query.where(
                cb.equal(cuota.get("facultadId"), facultadId),
                cb.equal(cuota.get("tipoChequeraId"), tipoChequeraId),
                cuota.get("chequeraSerieId").in(chequeraSerieIds));

        return entityManager.createQuery(query).getResultList().stream()
                .map(this::toChequeraCuotaDeudaPersona)
                .toList();
    }

    @Override
    public List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Sort sort) {
        return findWithSort((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("tipoChequeraId"), tipoChequeraId),
                cb.equal(root.get("chequeraSerieId"), chequeraSerieId),
                cb.equal(root.get("alternativaId"), alternativaId)
        }, sort);
    }

    @Override
    public List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte baja,
            BigDecimal importe1, Sort sort) {
        return findWithSort((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("tipoChequeraId"), tipoChequeraId),
                cb.equal(root.get("chequeraSerieId"), chequeraSerieId),
                cb.equal(root.get("alternativaId"), alternativaId),
                cb.equal(root.get("baja"), baja),
                cb.greaterThan(root.get("importe1"), importe1)
        }, sort);
    }

    @Override
    public List<ChequeraCuotaEntity> findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime referencia, BigDecimal importe1) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        return findWithSort((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("baja"), baja),
                cb.equal(root.get("pagado"), pagado),
                cb.lessThanOrEqualTo(root.get("vencimiento1"), referencia),
                cb.greaterThan(root.get("importe1"), importe1),
                predicadoClaves(cb, root, claves)
        }, null);
    }

    @Override
    public List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, Integer tipoChequeraId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime referencia, BigDecimal importe1) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        return findWithSort((cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("tipoChequeraId"), tipoChequeraId),
                cb.equal(root.get("baja"), baja),
                cb.equal(root.get("pagado"), pagado),
                cb.lessThanOrEqualTo(root.get("vencimiento1"), referencia),
                cb.greaterThan(root.get("importe1"), importe1),
                predicadoClaves(cb, root, claves)
        }, null);
    }

    private List<ChequeraCuotaEntity> findWithSort(WhereBuilder whereBuilder, Sort sort) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<ChequeraCuotaEntity> query = cb.createQuery(ChequeraCuotaEntity.class);
        Root<ChequeraCuotaEntity> root = query.from(ChequeraCuotaEntity.class);

        query.select(root);
        query.where(whereBuilder.build(cb, root));
        applySort(cb, query, root, sort);

        return entityManager.createQuery(query).getResultList();
    }

    private Predicate predicadoClaves(CriteriaBuilder cb, Root<ChequeraCuotaEntity> root,
                                      List<ChequeraCuotaSerieClave> claves) {
        List<Long> ids = claves.stream()
                .filter(Objects::nonNull)
                .map(ChequeraCuotaSerieClave::chequeraId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<Predicate> opciones = new ArrayList<>();
        List<ChequeraCuotaSerieClave> sinChequeraId = claves.stream()
                .filter(Objects::nonNull)
                .filter(c -> c.chequeraId() == null)
                .toList();
        if (!sinChequeraId.isEmpty()) {
            opciones.add(predicadoTriples(cb, root, sinChequeraId));
        }
        if (!ids.isEmpty()) {
            opciones.add(root.get("chequeraId").in(ids));
        }
        if (opciones.isEmpty()) {
            return cb.disjunction();
        }
        return cb.or(opciones.toArray(Predicate[]::new));
    }

    private Predicate predicadoTriples(CriteriaBuilder cb, Root<ChequeraCuotaEntity> root,
                                       List<ChequeraCuotaSerieClave> claves) {
        List<Predicate> opciones = new ArrayList<>();
        for (ChequeraCuotaSerieClave clave : claves) {
            opciones.add(cb.and(
                    cb.equal(root.get("facultadId"), clave.facultadId()),
                    cb.equal(root.get("tipoChequeraId"), clave.tipoChequeraId()),
                    cb.equal(root.get("chequeraSerieId"), clave.chequeraSerieId())));
        }
        return opciones.isEmpty() ? cb.disjunction() : cb.or(opciones.toArray(Predicate[]::new));
    }

    private static final int CLAVES_CHUNK = 5000;

    private record Periodo(int anho, int mes) implements Comparable<Periodo> {
        @Override
        public int compareTo(Periodo other) {
            int byAnho = Integer.compare(this.anho, other.anho);
            return byAnho != 0 ? byAnho : Integer.compare(this.mes, other.mes);
        }
    }

    private void applySort(CriteriaBuilder cb, CriteriaQuery<ChequeraCuotaEntity> query,
                           Root<ChequeraCuotaEntity> root, Sort sort) {
        if (sort == null || sort.isUnsorted()) {
            return;
        }
        List<Order> orders = new ArrayList<>();
        for (Sort.Order order : sort) {
            orders.add(order.isAscending() ? cb.asc(root.get(order.getProperty()))
                    : cb.desc(root.get(order.getProperty())));
        }
        query.orderBy(orders);
    }

    @FunctionalInterface
    private interface WhereBuilder {
        Predicate[] build(CriteriaBuilder cb, Root<ChequeraCuotaEntity> root);
    }

    private ChequeraCuotaDeudaPersona toChequeraCuotaDeudaPersona(Tuple row) {
        return ChequeraCuotaDeudaPersona.builder()
                .chequeraCuotaId(row.get("chequeraCuotaId", Long.class))
                .facultadId(row.get("facultadId", Integer.class))
                .tipoChequeraId(row.get("tipoChequeraId", Integer.class))
                .chequeraSerieId(row.get("chequeraSerieId", Long.class))
                .productoId(row.get("productoId", Integer.class))
                .alternativaId(row.get("alternativaId", Integer.class))
                .cuotaId(row.get("cuotaId", Integer.class))
                .mes(row.get("mes", Integer.class))
                .anho(row.get("anho", Integer.class))
                .vencimiento1(row.get("vencimiento1", OffsetDateTime.class))
                .importe1(row.get("importe1", BigDecimal.class))
                .pagado(row.get("pagado", Byte.class))
                .baja(row.get("baja", Byte.class))
                .compensada(row.get("compensada", Byte.class))
                .build();
    }

}

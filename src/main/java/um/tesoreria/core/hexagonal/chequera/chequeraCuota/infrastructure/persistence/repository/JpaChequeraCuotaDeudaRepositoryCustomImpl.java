package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeuda;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JpaChequeraCuotaDeudaRepositoryCustomImpl implements JpaChequeraCuotaDeudaRepositoryCustom {

    private final EntityManager entityManager;

    public JpaChequeraCuotaDeudaRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta,
                                                                 Pageable pageable) {
        return find(pageable, (cb, root) -> new Predicate[]{
                cb.between(root.get("vencimiento1"), desde, hasta)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndFacultadIdIn(OffsetDateTime desde,
                                                                                OffsetDateTime hasta,
                                                                                List<Integer> facultadIds,
                                                                                Pageable pageable) {
        return find(pageable, (cb, root) -> new Predicate[]{
                cb.between(root.get("vencimiento1"), desde, hasta),
                root.get("facultadId").in(facultadIds)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByVencimiento1BetweenAndChequeraIdIn(OffsetDateTime desde,
                                                                                OffsetDateTime hasta,
                                                                                Pageable pageable,
                                                                                List<Long> chequeraIds) {
        return find(pageable, (cb, root) -> new Predicate[]{
                cb.between(root.get("vencimiento1"), desde, hasta),
                root.get("chequeraId").in(chequeraIds)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByTipoChequeraIdInAndVencimiento1Between(List<Integer> tipoChequeraIds,
                                                                                   OffsetDateTime desde,
                                                                                   OffsetDateTime hasta) {
        return find(null, (cb, root) -> new Predicate[]{
                root.get("tipoChequeraId").in(tipoChequeraIds),
                cb.between(root.get("vencimiento1"), desde, hasta)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndSeriesAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Integer mes, Integer anho, Byte baja,
            Byte pagado, OffsetDateTime vencimiento, BigDecimal importe) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        return find(null, (cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("mes"), mes),
                cb.equal(root.get("anho"), anho),
                cb.equal(root.get("baja"), baja),
                cb.equal(root.get("pagado"), pagado),
                cb.lessThanOrEqualTo(root.get("vencimiento1"), vencimiento),
                cb.greaterThan(root.get("importe1"), importe),
                predicadoClaves(cb, root, claves)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
            Integer facultadId, List<ChequeraCuotaSerieClave> claves, Byte baja, Byte pagado,
            OffsetDateTime vencimiento, BigDecimal importe) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        return find(null, (cb, root) -> new Predicate[]{
                cb.equal(root.get("facultadId"), facultadId),
                cb.equal(root.get("baja"), baja),
                cb.equal(root.get("pagado"), pagado),
                cb.lessThanOrEqualTo(root.get("vencimiento1"), vencimiento),
                cb.greaterThan(root.get("importe1"), importe),
                predicadoClaves(cb, root, claves)
        });
    }

    @Override
    public List<ChequeraCuotaDeuda> findAllBySeriesAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
            List<ChequeraCuotaSerieClave> claves, Integer mes, Integer anho, Byte baja, Byte pagado,
            BigDecimal importe) {
        if (claves == null || claves.isEmpty()) {
            return List.of();
        }
        return find(null, (cb, root) -> new Predicate[]{
                cb.equal(root.get("mes"), mes),
                cb.equal(root.get("anho"), anho),
                cb.equal(root.get("baja"), baja),
                cb.equal(root.get("pagado"), pagado),
                cb.greaterThan(root.get("importe1"), importe),
                predicadoClaves(cb, root, claves)
        });
    }

    private List<ChequeraCuotaDeuda> find(Pageable pageable, WhereBuilder whereBuilder) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraCuotaEntity> root = query.from(ChequeraCuotaEntity.class);

        query.multiselect(
                root.get("chequeraCuotaId").alias("chequeraCuotaId"),
                root.get("chequeraId").alias("chequeraId"),
                root.get("facultadId").alias("facultadId"),
                root.get("tipoChequeraId").alias("tipoChequeraId"),
                root.get("chequeraSerieId").alias("chequeraSerieId"),
                root.get("productoId").alias("productoId"),
                root.get("alternativaId").alias("alternativaId"),
                root.get("cuotaId").alias("cuotaId"),
                root.get("mes").alias("mes"),
                root.get("anho").alias("anho"),
                root.get("arancelTipoId").alias("arancelTipoId"),
                root.get("vencimiento1").alias("vencimiento1"),
                root.get("importe1").alias("importe1"),
                root.get("importe1Original").alias("importe1Original"),
                root.get("vencimiento2").alias("vencimiento2"),
                root.get("importe2").alias("importe2"),
                root.get("importe2Original").alias("importe2Original"),
                root.get("vencimiento3").alias("vencimiento3"),
                root.get("importe3").alias("importe3"),
                root.get("importe3Original").alias("importe3Original"),
                root.get("codigoBarras").alias("codigoBarras"),
                root.get("i2Of5").alias("i2Of5"),
                root.get("pagado").alias("pagado"),
                root.get("baja").alias("baja"),
                root.get("manual").alias("manual"),
                root.get("compensada").alias("compensada"),
                root.get("tramoId").alias("tramoId"));

        Predicate[] predicates = whereBuilder.build(cb, root);
        query.where(predicates);

        var typedQuery = entityManager.createQuery(query);
        if (pageable != null && pageable.isPaged()) {
            typedQuery.setFirstResult((int) pageable.getOffset());
            typedQuery.setMaxResults(pageable.getPageSize());
        }
        return typedQuery.getResultList().stream().map(this::toDomain).toList();
    }

    private Predicate predicadoClaves(CriteriaBuilder cb, Root<ChequeraCuotaEntity> root,
                                      List<ChequeraCuotaSerieClave> claves) {
        List<Long> ids = claves.stream()
                .filter(java.util.Objects::nonNull)
                .map(ChequeraCuotaSerieClave::chequeraId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        List<Predicate> opciones = new ArrayList<>();
        List<ChequeraCuotaSerieClave> sinChequeraId = claves.stream()
                .filter(java.util.Objects::nonNull)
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

    private ChequeraCuotaDeuda toDomain(Tuple row) {
        Integer facultadId = row.get("facultadId", Integer.class);
        Integer tipoChequeraId = row.get("tipoChequeraId", Integer.class);
        Long chequeraSerieId = row.get("chequeraSerieId", Long.class);
        Integer arancelTipoId = row.get("arancelTipoId", Integer.class);
        var builder = ChequeraCuotaDeuda.builder()
                .chequeraCuotaId(row.get("chequeraCuotaId", Long.class))
                .chequeraId(row.get("chequeraId", Long.class))
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(row.get("productoId", Integer.class))
                .alternativaId(row.get("alternativaId", Integer.class))
                .cuotaId(row.get("cuotaId", Integer.class))
                .mes(row.get("mes", Integer.class) == null ? 0 : row.get("mes", Integer.class))
                .anho(row.get("anho", Integer.class) == null ? 0 : row.get("anho", Integer.class))
                .arancelTipoId(arancelTipoId == null ? null : arancelTipoId.longValue())
                .vencimiento1(row.get("vencimiento1", OffsetDateTime.class))
                .importe1(row.get("importe1", BigDecimal.class))
                .importe1Original(row.get("importe1Original", BigDecimal.class))
                .vencimiento2(row.get("vencimiento2", OffsetDateTime.class))
                .importe2(row.get("importe2", BigDecimal.class))
                .importe2Original(row.get("importe2Original", BigDecimal.class))
                .vencimiento3(row.get("vencimiento3", OffsetDateTime.class))
                .importe3(row.get("importe3", BigDecimal.class))
                .importe3Original(row.get("importe3Original", BigDecimal.class))
                .codigoBarras(row.get("codigoBarras", String.class))
                .i2Of5(row.get("i2Of5", String.class))
                .pagado(row.get("pagado", Byte.class) == null ? (byte) 0 : row.get("pagado", Byte.class))
                .baja(row.get("baja", Byte.class) == null ? (byte) 0 : row.get("baja", Byte.class))
                .manual(row.get("manual", Byte.class) == null ? (byte) 0 : row.get("manual", Byte.class))
                .tramoId(row.get("tramoId", Integer.class) == null ? 0 : row.get("tramoId", Integer.class));
        return builder.build();
    }

    @FunctionalInterface
    private interface WhereBuilder {
        Predicate[] build(CriteriaBuilder cb, Root<ChequeraCuotaEntity> root);
    }

}

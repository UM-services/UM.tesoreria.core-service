package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class JpaChequeraCuotaRepositoryCustomImpl implements JpaChequeraCuotaRepositoryCustom {

    private final EntityManager entityManager;

    public JpaChequeraCuotaRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<CuotaPeriodo> findCuotaPeriodosByLectivoId(Integer lectivoId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraCuotaEntity> cuota = query.from(ChequeraCuotaEntity.class);
        Join<ChequeraCuotaEntity, Object> serie = cuota.join("chequeraSerie", JoinType.INNER);

        Expression<Integer> mes = cuota.get("mes");
        Expression<Integer> anho = cuota.get("anho");
        query.multiselect(
                mes.alias("mes"),
                anho.alias("anho"),
                cb.count(cuota).alias("cantidad"));
        query.where(
                cb.equal(serie.get("lectivoId"), lectivoId),
                cb.greaterThan(cuota.<BigDecimal>get("importe1"), BigDecimal.ZERO));
        query.groupBy(mes, anho);
        query.orderBy(cb.asc(anho), cb.asc(mes));

        List<Tuple> rows = entityManager.createQuery(query).getResultList();
        return rows.stream()
                .map(row -> new CuotaPeriodo(
                        row.get("mes", Integer.class),
                        row.get("anho", Integer.class),
                        row.get("cantidad", Long.class)))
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
        Join<ChequeraCuotaEntity, Object> producto = cuota.join("producto", JoinType.LEFT);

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
                cuota.get("compensada").alias("compensada"),
                producto.<String>get("nombre").alias("productoNombre"));
        query.where(
                cb.equal(cuota.get("facultadId"), facultadId),
                cb.equal(cuota.get("tipoChequeraId"), tipoChequeraId),
                cuota.get("chequeraSerieId").in(chequeraSerieIds));

        return entityManager.createQuery(query).getResultList().stream()
                .map(this::toChequeraCuotaDeudaPersona)
                .toList();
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
                .productoNombre(row.get("productoNombre", String.class))
                .build();
    }

}

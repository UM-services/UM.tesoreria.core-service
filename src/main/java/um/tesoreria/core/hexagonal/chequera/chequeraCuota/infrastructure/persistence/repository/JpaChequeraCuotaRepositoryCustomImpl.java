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
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;

import java.math.BigDecimal;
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

}

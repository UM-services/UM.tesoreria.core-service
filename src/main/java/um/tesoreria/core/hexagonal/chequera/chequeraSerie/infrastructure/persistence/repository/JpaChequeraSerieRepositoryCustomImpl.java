package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

import java.util.List;

@Repository
public class JpaChequeraSerieRepositoryCustomImpl implements JpaChequeraSerieRepositoryCustom {

    private final EntityManager entityManager;

    public JpaChequeraSerieRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<FacultadSedeChequera> findAllFacultadSedeByLectivo(Integer lectivoId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<ChequeraSerieEntity> serie = query.from(ChequeraSerieEntity.class);
        Join<ChequeraSerieEntity, Object> facultad = serie.join("facultad", JoinType.INNER);
        Join<ChequeraSerieEntity, Object> geografica = serie.join("geografica", JoinType.INNER);

        Expression<Integer> facultadId = serie.get("facultadId");
        Expression<Integer> geograficaId = serie.get("geograficaId");
        Expression<String> facultadNombre = facultad.get("nombre");
        Expression<String> geograficaNombre = geografica.get("nombre");
        query.multiselect(
                facultadId.alias("facultadId"),
                facultadNombre.alias("facultad"),
                geograficaId.alias("geograficaId"),
                geograficaNombre.alias("geografica"),
                cb.count(serie).alias("cantidad"));
        query.where(cb.equal(serie.get("lectivoId"), lectivoId));
        query.groupBy(facultadId, facultadNombre, geograficaId, geograficaNombre);
        query.orderBy(cb.asc(facultadId), cb.asc(geograficaId));

        List<Tuple> rows = entityManager.createQuery(query).getResultList();
        return rows.stream()
                .map(row -> new FacultadSedeChequera(
                        row.get("facultadId", Integer.class),
                        row.get("facultad", String.class),
                        row.get("geograficaId", Integer.class),
                        row.get("geografica", String.class),
                        row.get("cantidad", Long.class)))
                .toList();
    }

}

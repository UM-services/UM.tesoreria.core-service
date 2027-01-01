package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.entity.ValorMovimientoEntity;

import java.util.ArrayList;
import java.util.List;

@Repository
public class JpaValorMovimientoRepositoryCustomImpl implements JpaValorMovimientoRepositoryCustom {

    private static final char ESCAPE_LIKE = '!';

    private final EntityManager entityManager;

    public JpaValorMovimientoRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Long> findIds(List<Long> valorMovimientoIds, Long numero, String nombreTitular) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<ValorMovimientoEntity> root = query.from(ValorMovimientoEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(root.get("valorMovimientoId").in(valorMovimientoIds));
        if (numero != null) {
            predicates.add(cb.equal(root.get("numero"), numero));
        }
        if (nombreTitular != null) {
            predicates.add(cb.like(root.get("nombreTitular"), "%" + escapeLike(nombreTitular) + "%", ESCAPE_LIKE));
        }
        query.select(root.get("valorMovimientoId")).where(predicates.toArray(Predicate[]::new));
        return entityManager.createQuery(query).getResultList();
    }

    private static String escapeLike(String texto) {
        return texto.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

}

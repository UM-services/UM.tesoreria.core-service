package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaSearchEntity;

import java.util.ArrayList;
import java.util.List;

public class JpaCuentaSearchRepositoryCustomImpl implements JpaCuentaSearchRepositoryCustom {

    private final EntityManager entityManager;

    public JpaCuentaSearchRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<CuentaSearchEntity> findAllByStrings(List<String> conditions, Boolean visible) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<CuentaSearchEntity> query = criteriaBuilder.createQuery(CuentaSearchEntity.class);
        Root<CuentaSearchEntity> root = query.from(CuentaSearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(
                criteriaBuilder.like(root.get("search"), "%" + condition + "%")));
        if (Boolean.TRUE.equals(visible)) {
            predicates.add(criteriaBuilder.equal(root.get("visible"), 1));
        }
        query.select(root).where(predicates.toArray(new Predicate[0]));
        query.orderBy(criteriaBuilder.asc(root.get("numeroCuenta")));
        return entityManager.createQuery(query).setMaxResults(50).getResultList();
    }
}

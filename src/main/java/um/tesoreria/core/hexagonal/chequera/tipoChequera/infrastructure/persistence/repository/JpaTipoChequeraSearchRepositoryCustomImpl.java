package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSearchEntity;

import java.util.ArrayList;
import java.util.List;

public class JpaTipoChequeraSearchRepositoryCustomImpl implements JpaTipoChequeraSearchRepositoryCustom {

    private final EntityManager entityManager;

    public JpaTipoChequeraSearchRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<TipoChequeraSearchEntity> findAllByStrings(List<String> conditions) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<TipoChequeraSearchEntity> criteriaQuery =
                criteriaBuilder.createQuery(TipoChequeraSearchEntity.class);
        Root<TipoChequeraSearchEntity> root = criteriaQuery.from(TipoChequeraSearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(
                criteriaBuilder.like(root.get("search"), "%" + condition + "%")));
        criteriaQuery.select(root).where(predicates.toArray(new Predicate[0]));
        criteriaQuery.orderBy(criteriaBuilder.asc(root.get("nombre")));
        return entityManager.createQuery(criteriaQuery).setMaxResults(50).getResultList();
    }

    @Override
    public List<TipoChequeraSearchEntity> findAllByStringsAndGeograficaId(List<String> conditions,
                                                                         Integer geograficaId) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<TipoChequeraSearchEntity> criteriaQuery =
                criteriaBuilder.createQuery(TipoChequeraSearchEntity.class);
        Root<TipoChequeraSearchEntity> root = criteriaQuery.from(TipoChequeraSearchEntity.class);
        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(
                criteriaBuilder.like(root.get("search"), "%" + condition + "%")));
        predicates.add(criteriaBuilder.equal(root.get("geograficaId"), geograficaId));
        criteriaQuery.select(root).where(predicates.toArray(new Predicate[0]));
        criteriaQuery.orderBy(criteriaBuilder.asc(root.get("nombre")));
        return entityManager.createQuery(criteriaQuery).setMaxResults(50).getResultList();
    }
}

package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoDetalleViewEntity;

import java.util.ArrayList;
import java.util.List;

@Repository
public class OrdenPagoDetalleViewRepositoryCustomImpl implements OrdenPagoDetalleViewRepositoryCustom {

    private final EntityManager entityManager;

    public OrdenPagoDetalleViewRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<OrdenPagoDetalleViewEntity> findAllByStrings(List<String> conditions) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrdenPagoDetalleViewEntity> query = criteriaBuilder.createQuery(OrdenPagoDetalleViewEntity.class);
        Root<OrdenPagoDetalleViewEntity> root = query.from(OrdenPagoDetalleViewEntity.class);

        List<Predicate> predicates = new ArrayList<>();
        conditions.forEach(condition -> predicates.add(criteriaBuilder.like(root.get("ordenPagoDetalle"), "%" + condition + "%")));
        query.select(root).where(predicates.toArray(new Predicate[0]));
        return entityManager.createQuery(query).setMaxResults(50).getResultList();
    }

}

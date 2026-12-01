package um.tesoreria.core.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import um.tesoreria.core.model.ContratoFactura;
import um.tesoreria.core.model.view.ContratoEnvioResumen;

@Repository
public class ContratoEnvioRepositoryCustomImpl implements ContratoEnvioRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<ContratoEnvioResumen> findResumen(OffsetDateTime desde, OffsetDateTime hasta) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = builder.createTupleQuery();
        Root<ContratoFactura> factura = query.from(ContratoFactura.class);

        Expression<BigDecimal> total = builder.sum(factura.get("importe"));
        query.multiselect(factura.get("acreditacion"), factura.get("envio"), builder.count(factura), total)
                .where(
                        builder.equal(factura.get("pendiente"), (byte) 0),
                        builder.isNotNull(factura.get("acreditacion")),
                        builder.between(factura.get("acreditacion"), desde, hasta))
                .groupBy(factura.get("acreditacion"), factura.get("envio"))
                .orderBy(builder.asc(factura.get("acreditacion")), builder.asc(factura.get("envio")));

        return entityManager.createQuery(query).getResultList().stream()
                .map(fila -> new ContratoEnvioResumen(
                        fila.get(0, OffsetDateTime.class),
                        fila.get(1, Integer.class),
                        fila.get(2, Long.class),
                        fila.get(3, BigDecimal.class)))
                .toList();
    }
}

package um.tesoreria.core.service.facade;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Referencia inversa del asiento a la orden: las líneas de `movcon` guardan el id de la orden
 * (`proveedormovimiento_id` y `proveedormovimiento_id_orden_pago`) aunque el puntero de la orden, de
 * sus valores o del libro banco se haya perdido. Sólo lee.
 */
@Component
public class OrdenPagoAsientos {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public boolean referenciadaPorAsientos(Long ordenPagoId) {
        Long lineas = entityManager.createQuery(
                        "select count(c) from CuentaMovimientoEntity c"
                                + " where c.proveedorMovimientoId = :id or c.proveedorMovimientoIdOrdenPago = :id", Long.class)
                .setParameter("id", ordenPagoId)
                .getSingleResult();
        return lineas > 0;
    }
}

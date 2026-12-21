package um.tesoreria.core.service.facade;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Bloqueos de fila para la eliminación de una orden de pago. Deben ser lo primero que ejecuta la
 * transacción: con REPEATABLE_READ una lectura común anterior fijaría la instantánea y la cascada
 * leería facturas viejas. Orden fijo: la orden, sus aplicaciones y sus facturas por id ascendente;
 * así dos eliminaciones que comparten una factura se serializan sin interbloqueo.
 */
@Component
public class OrdenPagoBloqueo {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    @SuppressWarnings("unchecked")
    public List<Long> bloquear(Long ordenPagoId) {
        entityManager.createNativeQuery("select MvP_ID from movprov where MvP_ID = :id for update")
                .setParameter("id", ordenPagoId)
                .getResultList();
        List<Number> aplicadas = entityManager
                .createNativeQuery("select OpC_MvP_ID from movprov_detallecomprobantes where OpC_OrP_ID = :id for update")
                .setParameter("id", ordenPagoId)
                .getResultList();
        List<Long> facturas = aplicadas.stream().map(Number::longValue).distinct().sorted().toList();
        if (!facturas.isEmpty()) {
            entityManager.createNativeQuery("select MvP_ID from movprov where MvP_ID in (:ids) order by MvP_ID for update")
                    .setParameter("ids", facturas)
                    .getResultList();
        }
        return facturas;
    }
}

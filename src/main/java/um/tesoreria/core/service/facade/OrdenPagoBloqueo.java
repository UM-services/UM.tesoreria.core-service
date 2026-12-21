package um.tesoreria.core.service.facade;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.LockTimeoutException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.PessimisticLockException;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;

import java.util.List;

/**
 * Bloqueos pesimistas de fila para la eliminación de una orden de pago. Deben ser lo primero que
 * ejecuta la transacción: con REPEATABLE_READ una lectura común anterior fijaría la instantánea y la
 * cascada leería facturas viejas. Orden fijo: la orden, sus aplicaciones y sus facturas por id
 * ascendente; así dos eliminaciones que comparten una factura se serializan sin interbloqueo.
 * El {@code EntityManager} directo lanza las excepciones de JPA sin traducir: un bloqueo vencido o un
 * interbloqueo se relanzan como {@link CannotAcquireLockException} (una {@code ConcurrencyFailureException}
 * de Spring), que el controller informa como 409.
 */
@Component
public class OrdenPagoBloqueo {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public List<Long> bloquear(Long ordenPagoId) {
        try {
            return tomar(ordenPagoId);
        } catch (LockTimeoutException | PessimisticLockException e) {
            throw new CannotAcquireLockException("No se pudo bloquear la orden de pago " + ordenPagoId + " o sus facturas", e);
        }
    }

    private List<Long> tomar(Long ordenPagoId) throws PersistenceException {
        entityManager.createQuery("select m.proveedorMovimientoId from ProveedorMovimientoEntity m where m.proveedorMovimientoId = :id", Long.class)
                .setParameter("id", ordenPagoId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList();
        List<Long> facturas = entityManager.createQuery("select p.proveedorMovimientoIdFactura from ProveedorPago p where p.proveedorMovimientoIdPago = :id order by p.proveedorMovimientoIdFactura", Long.class)
                .setParameter("id", ordenPagoId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultList()
                .stream()
                .distinct()
                .toList();
        if (!facturas.isEmpty()) {
            entityManager.createQuery("select m.proveedorMovimientoId from ProveedorMovimientoEntity m where m.proveedorMovimientoId in :ids order by m.proveedorMovimientoId", Long.class)
                    .setParameter("ids", facturas)
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                    .getResultList();
        }
        return facturas;
    }
}

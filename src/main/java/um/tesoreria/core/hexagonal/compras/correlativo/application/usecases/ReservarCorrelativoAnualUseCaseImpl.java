package um.tesoreria.core.hexagonal.compras.correlativo.application.usecases;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionTemplate;
import um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in.ReservarCorrelativoAnualUseCase;

import java.util.Optional;

/**
 * Implementación del contrato de reserva anual. Conserva la semántica del
 * {@code ReservaCorrelativoAnual} original: asegura la fila del ejercicio en una transacción
 * propia y luego incrementa con lock pesimista dentro de la transacción del llamador.
 */
@Slf4j
@Service
public class ReservarCorrelativoAnualUseCaseImpl implements ReservarCorrelativoAnualUseCase {

    private final TransactionOperations transaccionPropia;

    @Autowired
    public ReservarCorrelativoAnualUseCaseImpl(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        this.transaccionPropia = template;
    }

    ReservarCorrelativoAnualUseCaseImpl(TransactionOperations transaccionPropia) {
        this.transaccionPropia = transaccionPropia;
    }

    @Override
    public int reservar(Integer ejercicioId, Integer anio, Operaciones operaciones) {
        RuntimeException falloDelAsegurado = asegurar(ejercicioId, anio, operaciones);
        Optional<Integer> siguiente = operaciones.incrementarConLock(ejercicioId);
        return siguiente.orElseThrow(() -> new IllegalStateException(
                "No se pudo asegurar el correlativo del ejercicio " + ejercicioId, falloDelAsegurado));
    }

    private RuntimeException asegurar(Integer ejercicioId, Integer anio, Operaciones operaciones) {
        try {
            transaccionPropia.executeWithoutResult(status -> {
                if (operaciones.exists(ejercicioId)) {
                    return;
                }
                operaciones.crear(ejercicioId, anio);
            });
            return null;
        } catch (RuntimeException e) {
            log.debug("No se pudo crear la fila del correlativo del ejercicio {}: {}", ejercicioId, e.getMessage());
            return e;
        }
    }

}

package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface DeleteAsientoUseCase {
    void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable);

    /**
     * Borra sólo las líneas del comprobante indicado. Si el asiento tiene líneas de otro
     * comprobante, aborta con {@code AsientoConflictoException}.
     */
    void deleteAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId);

    /**
     * Variante para consumidores de otro slice: devuelve el mensaje de conflicto en lugar de
     * propagar la excepción propia de este slice. Vacío si el borrado se completó.
     */
    Optional<String> deleteAsientoComprobante(OffsetDateTime fechaContable, Integer ordenContable,
                                               Integer comprobanteId);
}

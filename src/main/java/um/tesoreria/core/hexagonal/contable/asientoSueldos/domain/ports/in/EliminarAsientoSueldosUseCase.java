package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in;

import java.time.OffsetDateTime;

/** Elimina el asiento de sueldos (sólo las líneas del comprobante de asiento). */
public interface EliminarAsientoSueldosUseCase {

    void eliminar(OffsetDateTime fecha, Integer orden);
}

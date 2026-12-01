package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.in;

import java.time.OffsetDateTime;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosResultado;

/** Consulta el asiento de sueldos de una fecha y un orden. */
public interface ConsultarAsientoSueldosUseCase {

    AsientoSueldosResultado consultar(OffsetDateTime fecha, Integer orden);
}

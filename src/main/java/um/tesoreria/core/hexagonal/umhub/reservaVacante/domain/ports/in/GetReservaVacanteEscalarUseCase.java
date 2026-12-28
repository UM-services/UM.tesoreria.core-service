package um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in;

import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;

import java.util.Optional;
import java.util.UUID;

/** Lectura escalar de una reserva, sin enriquecer persona, domicilio ni campaña. */
public interface GetReservaVacanteEscalarUseCase {

    Optional<ReservaVacante> getById(UUID reservaVacanteId);

}

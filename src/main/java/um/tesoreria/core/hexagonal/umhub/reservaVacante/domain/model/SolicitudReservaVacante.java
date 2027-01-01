package um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public record SolicitudReservaVacante(
        Integer tipoDocumento,
        String numeroDocumento,
        String nombre,
        String apellido,
        String email,
        UUID campanhaId,
        BigDecimal importe) {
}

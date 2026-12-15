package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import java.time.LocalDate;

public interface GenerarRecibosEmitidosUseCase {

    byte[] generar(Long userId, LocalDate fechaDesde, LocalDate fechaHasta);
}

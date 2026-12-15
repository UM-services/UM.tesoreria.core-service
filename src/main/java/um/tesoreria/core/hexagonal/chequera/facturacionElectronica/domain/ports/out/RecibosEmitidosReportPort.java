package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import java.time.LocalDate;

public interface RecibosEmitidosReportPort {

    byte[] generar(LocalDate fechaDesde, LocalDate fechaHasta);
}

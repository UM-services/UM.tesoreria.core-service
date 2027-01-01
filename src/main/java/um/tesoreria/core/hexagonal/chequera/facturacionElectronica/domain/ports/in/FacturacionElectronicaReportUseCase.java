package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;

import java.time.OffsetDateTime;
import java.util.List;

public interface FacturacionElectronicaReportUseCase {
    List<FacturacionElectronica> findAllByPeriodo(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);
}

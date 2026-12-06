package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;

import java.time.OffsetDateTime;
import java.util.List;

public interface FindAllInconsistenciasUseCase {

    List<ChequeraCuota> findAllInconsistencias(OffsetDateTime desde, OffsetDateTime hasta, Boolean reduced);

    List<ChequeraCuotaInconsistencia> findAllInconsistenciasResumen(OffsetDateTime desde, OffsetDateTime hasta);

    List<ChequeraCuota> findAllById(List<Long> chequeraCuotaIds);

}

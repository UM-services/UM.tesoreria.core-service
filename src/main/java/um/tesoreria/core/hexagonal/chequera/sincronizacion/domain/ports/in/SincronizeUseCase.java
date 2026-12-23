package um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.in;

import java.math.BigDecimal;

public interface SincronizeUseCase {
    void sincronizeInstitucional(Integer lectivoId, Integer facultadId);
    void sincronizeCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId);
    void sincronizeCarrera(Integer facultadId);
}

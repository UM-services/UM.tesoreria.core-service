package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository;

import java.time.OffsetDateTime;
import java.util.List;

public interface EnvioFacturacionCriteriaRepository {

    List<Long> findReclamables(int limite, OffsetDateTime ahora);
}

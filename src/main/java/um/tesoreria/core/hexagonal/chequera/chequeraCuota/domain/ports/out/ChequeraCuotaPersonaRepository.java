package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaPersona;

import java.math.BigDecimal;
import java.util.Optional;

public interface ChequeraCuotaPersonaRepository {
    Optional<ChequeraCuotaPersona> findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer anho, Integer mes);
}

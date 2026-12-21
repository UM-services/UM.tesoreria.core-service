package um.tesoreria.core.hexagonal.chequera.spoter.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.spoter.domain.model.SpoterChequeraSerieData;

import java.math.BigDecimal;
import java.util.Optional;

public interface SpoterUseCase {
    Optional<SpoterChequeraSerieData> makeChequeraSpoter(BigDecimal personaId, Integer documentoId,
                                                         String apellido, String nombre, Integer facultadId,
                                                         Integer geograficaId, Integer lectivoId, Integer planId,
                                                         Integer carreraId, String emailPersonal, String celular,
                                                         Integer cursoId);
}

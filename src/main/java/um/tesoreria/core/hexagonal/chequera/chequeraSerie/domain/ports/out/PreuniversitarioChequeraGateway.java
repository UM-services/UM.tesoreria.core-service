package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.LegajoPreuniversitario;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface PreuniversitarioChequeraGateway {

    Optional<Integer> findDocumentoIdByGuaraniTipoDocumento(Integer tipoDocumento);

    Optional<Integer> findGeograficaIdByUbicacion(Integer ubicacion);

    Optional<Integer> findFacultadIdByGuaraniResponsableAcademica(Integer responsableAcademica);

    Optional<Integer> findTipoChequeraIdByPropuestaAndLectivo(Integer propuesta, Integer lectivoId);

    Optional<Integer> findLectivoIdActual(OffsetDateTime fecha);

    Long findLastBuildVersion();

    LegajoPreuniversitario ensureLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                        Integer lectivoId, Integer geograficaId);
}

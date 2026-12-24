package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ArancelTipoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ClaseChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FacultadEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.GeograficaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoCuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.PlantillaArancelEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/** Catálogos de diseño, aranceles y localidades que consume la emisión. */
public interface EmisionCatalogoGateway {

    List<TipoChequeraEmision> tiposChequera();

    Optional<TipoChequeraEmision> findTipoChequera(Integer tipoChequeraId);

    List<ClaseChequeraEmision> clasesChequera();

    List<FacultadEmision> facultades();

    Optional<String> facultadNombre(Integer facultadId);

    List<GeograficaEmision> geograficas();

    Optional<String> geograficaNombre(Integer geograficaId);

    List<LectivoEmision> lectivos();

    Optional<String> lectivoNombre(Integer lectivoId);

    Optional<Integer> lectivoIdByFecha(OffsetDateTime fecha);

    List<ArancelTipoEmision> aranceles(boolean soloHabilitados);

    Optional<ArancelTipoEmision> findArancelTipo(Integer arancelTipoId);

    BigDecimal porcentajeArancel(Integer arancelTipoId, Integer productoId);

    List<LectivoCuotaEmision> diseno(Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    List<um.tesoreria.core.hexagonal.chequera.emision.domain.model.AlternativaEmision> alternativas(
            Integer facultadId, Integer lectivoId, Integer tipoChequeraId);

    List<PlantillaArancelEmision> plantilla(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                            Integer arancelTipoId);

    List<TipoChequeraEmision> tiposReferencia(Integer facultadId, Integer lectivoId, Integer geograficaId);
}

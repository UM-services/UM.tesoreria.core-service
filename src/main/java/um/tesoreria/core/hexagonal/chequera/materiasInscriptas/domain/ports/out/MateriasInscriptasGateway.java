package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.ChequeraSerieMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FacultadMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionGuaraniMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionMateriasSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.LectivoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.TipoChequeraMaterias;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MateriasInscriptasGateway {
    Optional<ChequeraSerieMaterias> findSerieByUnique(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId);

    Optional<TipoChequeraMaterias> findTipoChequera(Integer tipoChequeraId);

    Optional<InscripcionMateriasSium> findInscripcionSium(Integer facultadId, Integer lectivoId,
                                                           Integer geograficaId, BigDecimal personaId,
                                                           Integer documentoId);

    Optional<FacultadMaterias> findFacultad(Integer facultadId);

    Optional<LectivoMaterias> findLectivo(Integer lectivoId);

    List<InscripcionGuaraniMaterias> findInscripcionesGuarani(String nroDocumento, Integer anioAcademico,
                                                              Integer responsableAcademica);
}

package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieClave;

import java.util.List;

public interface GetChequeraSerieClavesUseCase {

    List<ChequeraSerieClave> findByLectivo(Integer lectivoId);

    List<ChequeraSerieClave> findByGeografica(Integer geograficaId);

    List<ChequeraSerieClave> findByFacultadAndLectivo(Integer facultadId, Integer lectivoId);

    List<ChequeraSerieClave> findByFacultadAndLectivoAndGeografica(Integer facultadId, Integer lectivoId,
                                                                  Integer geograficaId);

    List<ChequeraSerieClave> findByFacultadAndTipoAndLectivoAndGeografica(Integer facultadId, Integer tipoChequeraId,
                                                                         Integer lectivoId, Integer geograficaId);

    boolean tienePersonaYDocumento(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}

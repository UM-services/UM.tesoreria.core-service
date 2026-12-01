package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;

import java.time.OffsetDateTime;
import java.util.List;

public interface FindDebidasByFacultadAndLectivoAndGeograficaUseCase {

    List<ChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                       Integer geograficaId, OffsetDateTime referencia);

}

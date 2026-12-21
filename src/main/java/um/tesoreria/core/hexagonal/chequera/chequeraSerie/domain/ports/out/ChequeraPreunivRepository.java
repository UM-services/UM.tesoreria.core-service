package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraPreuniv;

import java.util.List;

public interface ChequeraPreunivRepository {
    List<ChequeraPreuniv> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> personaKeys);
    List<ChequeraPreuniv> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);
}

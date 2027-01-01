package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;

import java.util.List;

public interface TipoChequeraLectivoSedeRepository {
    List<TipoChequeraLectivoSede> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);
    List<TipoChequeraLectivoSede> findAllByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId,
                                                                                Integer lectivoId,
                                                                                Integer geograficaId);
}

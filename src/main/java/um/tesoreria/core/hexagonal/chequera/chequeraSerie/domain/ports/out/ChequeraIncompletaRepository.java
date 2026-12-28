package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraIncompleta;

import java.util.List;

public interface ChequeraIncompletaRepository {
    List<ChequeraIncompleta> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraIdIn(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer claseChequeraId);
}

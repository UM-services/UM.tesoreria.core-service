package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;

import java.math.BigDecimal;
import java.util.List;

public interface TipoChequeraSedeUseCase {
    List<TipoChequeraSede> findAll();
    List<TipoChequeraSede> findAllByGeograficaId(Integer geograficaId, String modulo);
    List<TipoChequeraSede> findAllByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId,
                                                           Integer geograficaId, String modulo);
    List<TipoChequeraSede> findAllByPersonaId(BigDecimal personaId, Integer documentoId, Integer lectivoId,
                                              Integer facultadId);
    List<TipoChequeraSede> findAllByLectivoIdAndGeograficaId(Integer lectivoId, Integer geograficaId);
    TipoChequeraSede findByTipoChequeraId(Integer tipoChequeraId);
}

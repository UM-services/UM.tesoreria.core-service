package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;

public interface TipoChequeraSedeGateway {
    List<Integer> findTipoChequeraIdsByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                                            Integer geograficaId);
    List<Integer> findTipoChequeraIdsByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId);
    List<Integer> findTipoChequeraIdsByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(BigDecimal personaId,
                                                                                       Integer documentoId,
                                                                                       Integer lectivoId,
                                                                                       Integer facultadId);
    List<Integer> findTipoChequeraIdsByGeograficaIdAndFacultadIdInAndLectivoIdIn(Integer geograficaId,
                                                                                 List<Integer> facultadIds,
                                                                                 List<Integer> lectivoIds);
}

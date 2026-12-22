package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSerieClave;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ChequeraCuotaReferenciaGateway {

    Optional<Long> findChequeraIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<Long> findChequeraIdsByPersona(BigDecimal personaId, Integer documentoId);

    List<Integer> findFacultadIdsByGrupo(Integer grupo);

    List<Integer> findClaseChequeraIdsByPosgrado();

    List<Integer> findClaseChequeraIdsByCurso();

    List<Integer> findClaseChequeraIdsByTitulo();

    List<Integer> findTipoChequeraIdsByClaseChequeraIds(List<Integer> claseChequeraIds);

    List<ChequeraCuotaSerieClave> findClavesByLectivo(Integer lectivoId);

    List<ChequeraCuotaSerieClave> findClavesByFacultadLectivo(Integer facultadId, Integer lectivoId);

    List<ChequeraCuotaSerieClave> findClavesByGeografica(Integer geograficaId);

    List<ChequeraCuotaSerieClave> findClavesByFacultadLectivoGeografica(Integer facultadId, Integer lectivoId,
                                                                        Integer geograficaId);

    List<ChequeraCuotaSerieClave> findClavesByFacultadTipoLectivoGeografica(Integer facultadId, Integer tipoChequeraId,
                                                                          Integer lectivoId, Integer geograficaId);

    Optional<String> findFacultadNombre(Integer facultadId);

    Optional<String> findTipoChequeraNombre(Integer tipoChequeraId);

    Optional<String> findLectivoNombre(Integer lectivoId);
}

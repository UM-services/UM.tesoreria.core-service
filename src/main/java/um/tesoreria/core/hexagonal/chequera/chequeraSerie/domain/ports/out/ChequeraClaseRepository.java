package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ChequeraClaseRepository {
    Optional<ChequeraClase> findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId, List<Integer> clases);
    Optional<ChequeraClase> findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer claseChequeraId, Integer lectivoId);
}

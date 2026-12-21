package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;

import java.math.BigDecimal;
import java.util.List;

public interface ChequeraClaseUseCase {
    ChequeraClase findChequeraGradoUnica(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                         Integer lectivoId);
    ChequeraClase findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
            Integer facultadId, BigDecimal personaId, Integer documentoId, Integer lectivoId, List<Integer> clases);
}

package um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;

import java.math.BigDecimal;
import java.util.List;

public interface FacultadPersonaRepository {

    List<FacultadPersona> findAllByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId,
                                                                       Integer lectivoId);
}

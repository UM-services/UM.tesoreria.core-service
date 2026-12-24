package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PersonaChequeraGateway {

    List<PersonaChequeraSerie> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                                              Integer geograficaId);

    List<PersonaChequeraSerie> findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                  Integer facultadId,
                                                                                  Integer geograficaId);

    List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId);

    List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(BigDecimal personaId,
                                                                                         Integer documentoId,
                                                                                         Integer facultadId,
                                                                                         Integer lectivoId);

    List<PersonaChequeraSerie> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId);

    Optional<PersonaChequeraSerie> findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId);

    Optional<PersonaChequeraSerie> findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId);

    Optional<PersonaChequeraSerie> findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId);

    Optional<PersonaChequeraSerie> findByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId,
            Integer tipoChequeraId);

    List<Integer> findFacultadesByUsuarioId(Long userId);

    List<String> findPersonaKeysByFacultades(List<Integer> facultadIds);

}

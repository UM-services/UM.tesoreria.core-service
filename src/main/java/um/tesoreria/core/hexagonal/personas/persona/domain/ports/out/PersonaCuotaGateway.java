package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraCuota;

import java.time.OffsetDateTime;
import java.util.List;

public interface PersonaCuotaGateway {

    List<PersonaChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId, OffsetDateTime referencia);

    List<PersonaChequeraCuota> findAllDebidasByProducto(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer alternativaId,
                                                        Integer productoId, OffsetDateTime referencia);

    List<PersonaChequeraCuota> findAllDebidasByFacultadAndLectivoAndGeografica(Integer facultadId,
                                                                              Integer tipoChequeraId,
                                                                              Integer lectivoId,
                                                                              Integer geograficaId,
                                                                              OffsetDateTime referencia);

}

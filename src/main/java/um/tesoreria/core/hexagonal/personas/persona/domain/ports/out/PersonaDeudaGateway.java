package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDeudaChequera;

import java.util.List;

public interface PersonaDeudaGateway {

    PersonaDeudaChequera calcularDeuda(PersonaChequeraSerie serie, boolean extended);

    List<PersonaCuotaDeudaPersona> findCuotasDeuda(Integer facultadId, Integer tipoChequeraId,
                                                   List<Long> chequeraSerieIds);

}

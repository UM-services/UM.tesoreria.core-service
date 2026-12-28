package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioFacultad;

import java.util.List;

public interface DomicilioFacultadGateway {

    List<DomicilioFacultad> findFacultades();

}

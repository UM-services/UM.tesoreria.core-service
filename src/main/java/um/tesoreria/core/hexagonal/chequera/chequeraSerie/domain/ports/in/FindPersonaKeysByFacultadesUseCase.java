package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import java.util.List;

public interface FindPersonaKeysByFacultadesUseCase {

    List<String> findPersonaKeysByFacultades(List<Integer> facultadIds);

}

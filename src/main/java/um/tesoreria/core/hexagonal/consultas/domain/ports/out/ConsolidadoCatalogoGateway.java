package um.tesoreria.core.hexagonal.consultas.domain.ports.out;

import java.util.Map;

public interface ConsolidadoCatalogoGateway {

    Map<Integer, String> facultadesNombres();

    Map<Integer, String> lectivosNombres();

    Map<Integer, String> tiposChequeraNombres();

    Map<Integer, String> geograficasNombres();

}

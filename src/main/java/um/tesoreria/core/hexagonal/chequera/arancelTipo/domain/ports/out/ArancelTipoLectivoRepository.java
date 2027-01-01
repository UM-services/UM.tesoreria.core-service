package um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;

import java.util.List;

public interface ArancelTipoLectivoRepository {

    List<ArancelTipoLectivo> findAllByLectivoIdIn(List<Integer> lectivoIds);

}

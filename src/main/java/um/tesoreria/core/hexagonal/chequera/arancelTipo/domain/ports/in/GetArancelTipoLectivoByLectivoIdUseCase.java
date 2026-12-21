package um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;

import java.util.List;

public interface GetArancelTipoLectivoByLectivoIdUseCase {

    List<ArancelTipoLectivo> findAllByLectivoId(Integer lectivoId);

}

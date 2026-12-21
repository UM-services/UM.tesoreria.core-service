package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;

import java.util.List;

public interface JpaChequeraCuotaRepositoryCustom {

    List<CuotaPeriodo> findCuotaPeriodosByLectivoId(Integer lectivoId);

}

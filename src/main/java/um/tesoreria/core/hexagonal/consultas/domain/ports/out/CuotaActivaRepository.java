package um.tesoreria.core.hexagonal.consultas.domain.ports.out;

import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaActiva;

import java.util.List;

public interface CuotaActivaRepository {

    List<CuotaActiva> findAllByMesAndAnho(Integer mes, Integer anho);

}

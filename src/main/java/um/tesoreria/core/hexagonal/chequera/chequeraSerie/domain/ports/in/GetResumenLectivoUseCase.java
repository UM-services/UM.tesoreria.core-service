package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.FacultadSedeChequera;
import java.util.List;

public interface GetResumenLectivoUseCase {
    List<FacultadSedeChequera> resumenLectivo(Integer lectivoId);
}

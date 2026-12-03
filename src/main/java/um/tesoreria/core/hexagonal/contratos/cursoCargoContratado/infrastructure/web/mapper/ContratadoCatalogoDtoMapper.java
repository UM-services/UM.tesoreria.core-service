package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CargoTipoContratadoResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoContratadoResponse;

@Component
public class ContratadoCatalogoDtoMapper {

    public CursoContratadoResponse toResponse(CursoHaberes curso) {
        if (curso == null) {
            return null;
        }
        return new CursoContratadoResponse(
                curso.getCursoId(),
                curso.getNombre(),
                curso.getFacultadId(),
                curso.getGeograficaId(),
                curso.getAnual(),
                curso.getSemestre1(),
                curso.getSemestre2());
    }

    public CargoTipoContratadoResponse toResponse(CargoTipo cargo) {
        if (cargo == null) {
            return null;
        }
        return new CargoTipoContratadoResponse(cargo.getCargoTipoId(), cargo.getNombre(), cargo.getACargo());
    }

}

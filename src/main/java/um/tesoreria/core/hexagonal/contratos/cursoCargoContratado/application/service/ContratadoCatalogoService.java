package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CatalogoHaberesPort;

/** Catálogo de cursos y tipos de cargo para la asignación de contratados. */
@Service
@RequiredArgsConstructor
public class ContratadoCatalogoService {

    private final CatalogoHaberesPort catalogoHaberesPort;

    public List<CargoTipo> cargos() {
        return catalogoHaberesPort.cargos();
    }

    public List<CursoHaberes> cursos(Integer facultadId, Integer geograficaId) {
        return catalogoHaberesPort.cursos(facultadId, geograficaId);
    }

    public List<CursoHaberes> buscarCursos(Integer facultadId, Integer geograficaId, List<String> condiciones) {
        List<String> terminos = condiciones == null ? List.of()
                : condiciones.stream()
                        .map(String::trim)
                        .filter(termino -> !termino.isEmpty())
                        .toList();
        if (terminos.isEmpty()) {
            return catalogoHaberesPort.cursos(facultadId, geograficaId);
        }
        return catalogoHaberesPort.buscarCursos(facultadId, geograficaId, terminos);
    }

}

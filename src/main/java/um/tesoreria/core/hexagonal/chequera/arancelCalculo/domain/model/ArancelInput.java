package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

import java.util.List;

public record ArancelInput(Integer planVersion, List<ArancelInputMateria> materias,
                           List<ArancelInputMateria> planMaterias, List<String> advertencias) {
}

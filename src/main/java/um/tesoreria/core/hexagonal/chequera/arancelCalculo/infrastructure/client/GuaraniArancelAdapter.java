package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.tesoreria.guarani.GuaraniArancelClient;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInput;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInputMateria;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.PeriodoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out.GuaraniArancelPort;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GuaraniArancelAdapter implements GuaraniArancelPort {

    private final GuaraniArancelClient client;

    @Override
    public ArancelInput getInput(String documento, Integer anioAcademico, Integer responsableAcademicaId,
                                 Integer ubicacionId, Integer planVersion) {
        GuaraniArancelClient.ArancelInputResponse response = client.getInput(
                new GuaraniArancelClient.ArancelInputRequest(documento, anioAcademico,
                        responsableAcademicaId, ubicacionId, planVersion));
        if (response == null) {
            return new ArancelInput(null, List.of(), List.of(), List.of("Guaraní no devolvió datos"));
        }
        return new ArancelInput(
                response.planVersion(),
                materias(response.materias()),
                materias(response.planMaterias()),
                response.advertencias() == null ? List.of() : response.advertencias());
    }

    private List<ArancelInputMateria> materias(List<GuaraniArancelClient.ArancelMateriaResponse> materias) {
        if (materias == null) {
            return List.of();
        }
        return materias.stream()
                .map(materia -> new ArancelInputMateria(
                        materia.materiaId(),
                        materia.nombre(),
                        materia.anioPlan(),
                        PeriodoArancel.desde(materia.periodo())))
                .toList();
    }
}

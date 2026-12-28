package um.tesoreria.core.hexagonal.academico.carrera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.SyncCarreraUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.out.CarreraRepository;

@Component
@RequiredArgsConstructor
public class SyncCarreraUseCaseImpl implements SyncCarreraUseCase {
    private final CarreraRepository repository;

    @Override
    public boolean exists(Integer facultadId, Integer planId, Integer carreraId) {
        return repository.findByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId).isPresent();
    }

    @Override
    public void create(Integer facultadId, Integer planId, Integer carreraId, String nombre, String iniciales,
                       String titulo, Byte trabajoFinal, String resolucion, Byte chequeraUnica, Integer bloqueId,
                       Integer obligatorias, Integer optativas, Byte vigente) {
        repository.save(Carrera.builder().facultadId(facultadId).planId(planId).carreraId(carreraId)
                .nombre(nombre).iniciales(iniciales).titulo(titulo)
                .trabajofinal(trabajoFinal == null ? (byte) 0 : trabajoFinal)
                .resolucion(resolucion)
                .chequeraunica(chequeraUnica == null ? (byte) 0 : chequeraUnica)
                .bloqueId(bloqueId).obligatorias(obligatorias == null ? 0 : obligatorias)
                .optativas(optativas == null ? 0 : optativas)
                .vigente(vigente == null ? (byte) 0 : vigente).build());
    }
}

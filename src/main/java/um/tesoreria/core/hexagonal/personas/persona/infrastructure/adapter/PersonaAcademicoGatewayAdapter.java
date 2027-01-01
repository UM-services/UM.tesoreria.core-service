package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetPlanByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.GetCarreraChequeraByCursoUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarrera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarreraChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPlan;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaAcademicoGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaAcademicoGatewayAdapter implements PersonaAcademicoGateway {

    private final GetCarreraChequeraByCursoUseCase getCarreraChequeraByCursoUseCase;
    private final GetPlanByFacultadIdUseCase getPlanByFacultadIdUseCase;
    private final GetCarreraByFacultadIdUseCase getCarreraByFacultadIdUseCase;

    @Override
    public List<PersonaCarreraChequera> findCarreraChequeraByCurso(Integer facultadId, Integer lectivoId,
                                                                  Integer geograficaId, Integer claseChequeraId,
                                                                  Integer curso) {
        return getCarreraChequeraByCursoUseCase
                .getCarreraChequeraByCurso(facultadId, lectivoId, geograficaId, claseChequeraId, curso).stream()
                .map(carrera -> PersonaCarreraChequera.builder()
                        .carreraKey(carrera.getCarreraKey())
                        .tipoChequeraId(carrera.getTipoChequeraId())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaPlan> findPlanesByFacultadId(Integer facultadId) {
        return getPlanByFacultadIdUseCase.getPlanByFacultadId(facultadId).stream()
                .map(plan -> PersonaPlan.builder()
                        .planId(plan.getPlanId())
                        .nombre(plan.getNombre())
                        .build())
                .toList();
    }

    @Override
    public List<PersonaCarrera> findCarrerasByFacultadId(Integer facultadId) {
        return getCarreraByFacultadIdUseCase.getCarreraByFacultadId(facultadId).stream()
                .map(carrera -> PersonaCarrera.builder()
                        .planId(carrera.getPlanId())
                        .carreraId(carrera.getCarreraId())
                        .nombre(carrera.getNombre())
                        .build())
                .toList();
    }

}

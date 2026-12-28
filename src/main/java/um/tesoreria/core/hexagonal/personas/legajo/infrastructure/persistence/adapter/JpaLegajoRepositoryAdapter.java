package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.Legajo;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoCarrera;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.out.LegajoRepository;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity.LegajoEntity;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.mapper.LegajoMapper;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.repository.JpaLegajoRepository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaLegajoRepositoryAdapter implements LegajoRepository {

    private final JpaLegajoRepository jpaLegajoRepository;
    private final LegajoMapper mapper;
    private final GetCarreraByFacultadIdUseCase getCarreraByFacultadIdUseCase;
    private final GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase getCarreraByUniqueUseCase;

    @Override
    public List<Legajo> findAllByFacultadId(Integer facultadId) {
        Map<String, LegajoCarrera> carrerasPorClave = getCarreraByFacultadIdUseCase.getCarreraByFacultadId(facultadId)
                .stream()
                .map(carrera -> toCarrera(carrera))
                .collect(Collectors.toMap(
                        carrera -> carrera.getPlanId() + ":" + carrera.getCarreraId(),
                        Function.identity(), (a, b) -> a));
        return mapper.toDomain(jpaLegajoRepository.findAllByFacultadId(facultadId)).stream()
                .peek(legajo -> legajo.setCarrera(buscarCarrera(carrerasPorClave,
                        legajo.getPlanId(), legajo.getCarreraId())))
                .toList();
    }

    @Override
    public Optional<Legajo> findByFacultadIdAndPersonaIdAndDocumentoId(Integer facultadId, BigDecimal personaId,
                                                                       Integer documentoId) {
        return jpaLegajoRepository.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId, documentoId)
                .map(entity -> {
                    Legajo legajo = mapper.toDomain(entity);
                    enriquecerCarrera(legajo);
                    return legajo;
                });
    }

    @Override
    public List<Legajo> saveAll(List<Legajo> legajos) {
        List<LegajoEntity> entities = mapper.toEntity(legajos);
        List<Legajo> guardados = mapper.toDomain(jpaLegajoRepository.saveAll(entities));
        Map<Long, Legajo> originales = new HashMap<>();
        for (Legajo legajo : legajos) {
            if (legajo.getLegajoId() != null) {
                originales.put(legajo.getLegajoId(), legajo);
            }
        }
        for (int i = 0; i < guardados.size(); i++) {
            Legajo guardado = guardados.get(i);
            Legajo original = guardado.getLegajoId() != null
                    ? originales.get(guardado.getLegajoId())
                    : (i < legajos.size() ? legajos.get(i) : null);
            if (original != null) {
                guardado.setCarrera(original.getCarrera());
            }
        }
        return guardados;
    }

    @Override
    public Legajo save(Legajo legajo) {
        LegajoEntity entity = mapper.toEntity(legajo);
        LegajoEntity saved = jpaLegajoRepository.save(entity);
        Legajo guardado = mapper.toDomain(saved);
        if (guardado != null) {
            guardado.setCarrera(legajo.getCarrera());
        }
        return guardado;
    }

    private void enriquecerCarrera(Legajo legajo) {
        if (legajo == null || legajo.getFacultadId() == null || legajo.getPlanId() == null
                || legajo.getCarreraId() == null) {
            return;
        }
        getCarreraByUniqueUseCase
                .getCarreraByFacultadIdAndPlanIdAndCarreraId(legajo.getFacultadId(), legajo.getPlanId(),
                        legajo.getCarreraId())
                .ifPresent(carrera -> legajo.setCarrera(toCarrera(carrera)));
    }

    private LegajoCarrera buscarCarrera(Map<String, LegajoCarrera> carrerasPorClave, Integer planId,
                                        Integer carreraId) {
        if (planId == null || carreraId == null) {
            return null;
        }
        return carrerasPorClave.get(planId + ":" + carreraId);
    }

    private LegajoCarrera toCarrera(
            um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera carrera) {
        return LegajoCarrera.builder()
                .uniqueId(carrera.getUniqueId())
                .facultadId(carrera.getFacultadId())
                .planId(carrera.getPlanId())
                .carreraId(carrera.getCarreraId())
                .nombre(carrera.getNombre())
                .iniciales(carrera.getIniciales())
                .titulo(carrera.getTitulo())
                .trabajofinal(carrera.getTrabajofinal())
                .resolucion(carrera.getResolucion())
                .chequeraunica(carrera.getChequeraunica())
                .bloqueId(carrera.getBloqueId())
                .obligatorias(carrera.getObligatorias())
                .optativas(carrera.getOptativas())
                .vigente(carrera.getVigente())
                .build();
    }

}

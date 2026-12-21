package um.tesoreria.core.hexagonal.chequera.sincronizacion.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.CarreraFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.PlanFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.in.SincronizeUseCase;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.out.SincronizacionGateway;

import java.math.BigDecimal;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class SincronizeService implements SincronizeUseCase {

    private final SincronizacionGateway gateway;

    @Override
    @Transactional
    public void sincronizeInstitucional(Integer lectivoId, Integer facultadId) {
        for (var serie : gateway.findSeriesByLectivoAndFacultad(lectivoId, facultadId)) {
            gateway.findInfoLdap(serie.personaId())
                    .ifPresent(ldap -> gateway.actualizarEmailInstitucional(serie.personaId(),
                            serie.documentoId(), ldap.emailInstitucional()));
        }
    }

    @Override
    @Transactional
    public void sincronizeCarreraAlumno(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        LegajoFacultadData legajoFacultad = gateway.findLegajoFacultad(facultadId, personaId, documentoId)
                .orElse(null);
        if (legajoFacultad == null) {
            log.debug("Sin LEGAJO");
            return;
        }
        PlanFacultadData planFacultad = gateway.findPlanFacultad(legajoFacultad.facultadId(),
                legajoFacultad.planId()).orElse(null);
        if (planFacultad == null) {
            log.debug("Sin PLAN");
            return;
        }
        CarreraFacultadData carreraFacultad = gateway.findCarreraFacultad(legajoFacultad.facultadId(),
                legajoFacultad.planId(), legajoFacultad.carreraId()).orElse(null);
        if (carreraFacultad == null) {
            log.debug("Sin CARRERA");
            return;
        }
        if (!gateway.existsPlan(planFacultad.facultadId(), planFacultad.planId())) {
            gateway.createPlan(planFacultad);
        }
        if (!gateway.existsCarrera(carreraFacultad.facultadId(), carreraFacultad.planId(),
                carreraFacultad.carreraId())) {
            Objects.requireNonNull(carreraFacultad.nombre());
            Objects.requireNonNull(carreraFacultad.iniciales());
            Objects.requireNonNull(carreraFacultad.titulo());
            Objects.requireNonNull(carreraFacultad.resolucion());
            gateway.createCarrera(carreraFacultad);
        }
        Long legajoId = null;
        boolean update = true;
        var legajo = gateway.findLegajoInfo(facultadId, personaId, documentoId).orElse(null);
        if (legajo != null) {
            legajoId = legajo.legajoId();
            if (Objects.equals(legajoFacultad.planId(), legajo.planId())
                    && Objects.equals(legajoFacultad.carreraId(), legajo.carreraId())) {
                update = false;
            }
        }
        assert legajoFacultad.lectivoId() != null;
        Integer lectivoId = legajoFacultad.lectivoId();
        if (lectivoId == 0) {
            lectivoId = null;
        }
        if (update) {
            assert legajoFacultad.numeroLegajo() != null;
            gateway.saveLegajo(legajoId, personaId, documentoId, facultadId,
                    legajoFacultad.numeroLegajo(), legajoFacultad.fecha(), lectivoId,
                    legajoFacultad.planId(), legajoFacultad.carreraId(), legajoFacultad.geograficaId(),
                    legajoFacultad.contrasenha(), legajoFacultad.intercambio(), (byte) 1);
        }
    }

    @Override
    @Transactional
    public void sincronizeCarrera(Integer facultadId) {
        var planesFacultad = gateway.findAllPlanFacultad(facultadId);
        var carrerasFacultad = gateway.findAllCarreraFacultad(facultadId);
        for (PlanFacultadData planFacultad : planesFacultad) {
            if (!gateway.existsPlan(planFacultad.facultadId(), planFacultad.planId())) {
                gateway.createPlan(planFacultad);
            }
        }
        for (CarreraFacultadData carreraFacultad : carrerasFacultad) {
            if (!gateway.existsCarrera(carreraFacultad.facultadId(), carreraFacultad.planId(),
                    carreraFacultad.carreraId())) {
                Objects.requireNonNull(carreraFacultad.nombre());
                Objects.requireNonNull(carreraFacultad.iniciales());
                Objects.requireNonNull(carreraFacultad.titulo());
                Objects.requireNonNull(carreraFacultad.resolucion());
                gateway.createCarrera(carreraFacultad);
            }
        }
    }
}

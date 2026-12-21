package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.SyncCarreraUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.SyncPlanUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.CarreraFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoInfoData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.PlanFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionLdapData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionSerieData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.out.SincronizacionGateway;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.SincronizacionFacultadClient;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.CarreraFacultadResponse;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.LegajoFacultadResponse;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.PlanFacultadResponse;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.SincronizacionDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.SyncLegajoUseCase;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in.InfoLdapUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SincronizacionGatewayAdapter implements SincronizacionGateway {

    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase;
    private final InfoLdapUseCase infoLdapUseCase;
    private final SincronizacionDomicilioUseCase sincronizacionDomicilioUseCase;
    private final SincronizacionFacultadClient client;
    private final SyncPlanUseCase syncPlanUseCase;
    private final SyncCarreraUseCase syncCarreraUseCase;
    private final SyncLegajoUseCase syncLegajoUseCase;

    @Override
    public List<SincronizacionSerieData> findSeriesByLectivoAndFacultad(Integer lectivoId, Integer facultadId) {
        return getChequeraSerieByFacultadUseCase.getAllByLectivoAndFacultad(lectivoId, facultadId).stream()
                .map(s -> new SincronizacionSerieData(s.getPersonaId(), s.getDocumentoId())).toList();
    }

    @Override
    public Optional<SincronizacionLdapData> findInfoLdap(BigDecimal personaId) {
        try {
            var info = infoLdapUseCase.findByPersonaId(personaId);
            if (info.getPersonaId() == null) return Optional.empty();
            return Optional.of(new SincronizacionLdapData(info.getEmailInstitucional()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public void actualizarEmailInstitucional(BigDecimal personaId, Integer documentoId, String email) {
        sincronizacionDomicilioUseCase.actualizarEmailInstitucional(personaId, documentoId, email);
    }

    @Override
    public Optional<LegajoFacultadData> findLegajoFacultad(Integer facultadId, BigDecimal personaId,
                                                           Integer documentoId) {
        try {
            LegajoFacultadResponse r = client.findLegajoFacultad(facultadId, personaId, documentoId);
            if (r == null) return Optional.empty();
            return Optional.of(new LegajoFacultadData(r.personaId(), r.documentoId(), r.facultadId(),
                    r.legajoId(), r.geograficaId(), r.numeroLegajo(), r.lectivoId(), r.fecha(), r.planId(),
                    r.carreraId(), r.contrasenha(), r.intercambio()));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<PlanFacultadData> findPlanFacultad(Integer facultadId, Integer planId) {
        try {
            PlanFacultadResponse r = client.findPlanFacultad(facultadId, planId);
            if (r == null) return Optional.empty();
            return Optional.of(toPlan(r));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<CarreraFacultadData> findCarreraFacultad(Integer facultadId, Integer planId,
                                                             Integer carreraId) {
        try {
            CarreraFacultadResponse r = client.findCarreraFacultad(facultadId, planId, carreraId);
            if (r == null) return Optional.empty();
            return Optional.of(toCarrera(r));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<PlanFacultadData> findAllPlanFacultad(Integer facultadId) {
        return client.findAllPlanFacultad(facultadId).stream().map(this::toPlan).toList();
    }

    @Override
    public List<CarreraFacultadData> findAllCarreraFacultad(Integer facultadId) {
        return client.findAllCarreraFacultad(facultadId).stream().map(this::toCarrera).toList();
    }

    @Override
    public boolean existsPlan(Integer facultadId, Integer planId) {
        return syncPlanUseCase.exists(facultadId, planId);
    }

    @Override
    public void createPlan(PlanFacultadData data) {
        syncPlanUseCase.create(data.facultadId(), data.planId(), data.nombre(), data.fecha(), data.publicar());
    }

    @Override
    public boolean existsCarrera(Integer facultadId, Integer planId, Integer carreraId) {
        return syncCarreraUseCase.exists(facultadId, planId, carreraId);
    }

    @Override
    public void createCarrera(CarreraFacultadData data) {
        syncCarreraUseCase.create(data.facultadId(), data.planId(), data.carreraId(), data.nombre(),
                data.iniciales(), data.titulo(), data.trabajoFinal(), data.resolucion(), data.chequeraUnica(),
                data.bloqueId(), data.obligatorias(), data.optativas(), data.vigente());
    }

    @Override
    public Optional<LegajoInfoData> findLegajoInfo(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return syncLegajoUseCase.findInfo(facultadId, personaId, documentoId)
                .map(l -> new LegajoInfoData(l.legajoId(), l.planId(), l.carreraId()));
    }

    @Override
    public void saveLegajo(Long legajoId, BigDecimal personaId, Integer documentoId, Integer facultadId,
                           Long numeroLegajo, OffsetDateTime fecha, Integer lectivoId, Integer planId,
                           Integer carreraId, Integer geograficaId, String contrasenha, byte intercambio,
                           byte tieneCarrera) {
        syncLegajoUseCase.save(legajoId, personaId, documentoId, facultadId, numeroLegajo, fecha,
                lectivoId, planId, carreraId, geograficaId, contrasenha, intercambio, tieneCarrera);
    }

    private PlanFacultadData toPlan(PlanFacultadResponse r) {
        return new PlanFacultadData(r.facultadId(), r.planId(), r.uniqueId(), r.nombre(), r.fecha(),
                r.publicar(), r.semanas());
    }

    private CarreraFacultadData toCarrera(CarreraFacultadResponse r) {
        return new CarreraFacultadData(r.facultadId(), r.planId(), r.carreraId(), r.uniqueId(), r.nombre(),
                r.iniciales(), r.titulo(), r.trabajoFinal(), r.resolucion(), r.chequeraUnica(), r.bloqueId(),
                r.obligatorias(), r.optativas(), r.vigente());
    }
}

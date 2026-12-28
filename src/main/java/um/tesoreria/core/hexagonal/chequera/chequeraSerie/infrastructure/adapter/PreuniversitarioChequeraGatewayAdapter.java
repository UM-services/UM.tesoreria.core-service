package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.build.domain.ports.in.GetLastBuildUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.LegajoPreuniversitario;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.PreuniversitarioChequeraGateway;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByGuaraniResponsableAcademicaUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.ports.in.GetGuaraniPropuestaTipoChequeraByPropuestaAndLectivoUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.domain.ports.in.GetGuaraniUbicacionByUbicacionUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByGuaraniTipoDocumentoUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.SyncLegajoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PreuniversitarioChequeraGatewayAdapter implements PreuniversitarioChequeraGateway {

    private final GetDocumentoByGuaraniTipoDocumentoUseCase getDocumentoUseCase;
    private final GetGuaraniUbicacionByUbicacionUseCase getUbicacionUseCase;
    private final GetFacultadByGuaraniResponsableAcademicaUseCase getFacultadUseCase;
    private final GetGuaraniPropuestaTipoChequeraByPropuestaAndLectivoUseCase getPropuestaUseCase;
    private final GetLectivoByFechaUseCase getLectivoByFechaUseCase;
    private final GetLastBuildUseCase getLastBuildUseCase;
    private final SyncLegajoUseCase syncLegajoUseCase;

    @Override
    public Optional<Integer> findDocumentoIdByGuaraniTipoDocumento(Integer tipoDocumento) {
        return getDocumentoUseCase.getDocumentoByGuaraniTipoDocumento(tipoDocumento)
                .map(documento -> documento.getDocumentoId());
    }

    @Override
    public Optional<Integer> findGeograficaIdByUbicacion(Integer ubicacion) {
        return getUbicacionUseCase.getByUbicacion(ubicacion).map(guarani -> guarani.getGeograficaId());
    }

    @Override
    public Optional<Integer> findFacultadIdByGuaraniResponsableAcademica(Integer responsableAcademica) {
        return getFacultadUseCase.getByGuaraniResponsableAcademica(responsableAcademica)
                .map(facultad -> facultad.getFacultadId());
    }

    @Override
    public Optional<Integer> findTipoChequeraIdByPropuestaAndLectivo(Integer propuesta, Integer lectivoId) {
        return getPropuestaUseCase.getByPropuestaAndLectivo(propuesta, lectivoId)
                .map(propuestaTipo -> propuestaTipo.getTipoChequeraId());
    }

    @Override
    public Optional<Integer> findLectivoIdActual(OffsetDateTime fecha) {
        return getLectivoByFechaUseCase.getLectivoByFecha(fecha).map(lectivo -> lectivo.getLectivoId());
    }

    @Override
    public Long findLastBuildVersion() {
        return getLastBuildUseCase.getLastBuild()
                .map(build -> build.getBuild())
                .orElseThrow(() -> new IllegalStateException("No hay build"));
    }

    @Override
    public LegajoPreuniversitario ensureLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                               Integer lectivoId, Integer geograficaId) {
        var legajo = syncLegajoUseCase.ensurePreuniversitarioLegajo(facultadId, personaId, documentoId,
                lectivoId, geograficaId);
        return new LegajoPreuniversitario(legajo.getLegajoId(), legajo.getPersonaId(), legajo.getDocumentoId(),
                legajo.getFacultadId(), legajo.getNumeroLegajo(), legajo.getFecha(), legajo.getLectivoId(),
                legajo.getGeograficaId());
    }
}

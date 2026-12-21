package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.application.exception.MateriasInscriptasException;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.AgrupadorMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.ChequeraSerieMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.EstadoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FuenteMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionGuaraniMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionMateriasSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaAgrupable;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaCursadaSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaGuaraniCursada;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriasEstado;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.PeriodoCursada;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.TipoChequeraMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.ports.in.GetMateriasInscriptasUseCase;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.ports.out.MateriasInscriptasGateway;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Arma las materias inscriptas de una chequera de grado con los datos de SIUM y Guaraní, sin mezclar fuentes.
 * <ul>
 *   <li>La chequera debe existir: si no, {@code MateriasInscriptasException} sube al controller.</li>
 *   <li>Sin clase de chequera, o con {@code grado != 1}: lista vacía, sin llamar a la facultad.</li>
 *   <li>Cualquier {@code RuntimeException} de la llamada, la conversión o el agrupado da
 *       {@code SIUM/NO_DISPONIBLE} y un {@code warn} con facultad, chequera, clase de la excepción y status HTTP.
 *       El {@code warn} nunca lleva el mensaje, el cuerpo, la URL ni el stack trace.</li>
 *   <li>Sin inscripción: {@code SIUM/SIN_INSCRIPCION}.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class GetMateriasInscriptasUseCaseImpl implements GetMateriasInscriptasUseCase {

    private static final byte GRADO = 1;

    private final MateriasInscriptasGateway gateway;

    @Override
    public List<MateriasEstado> getMateriasInscriptas(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId) {
        log.debug("Processing GetMateriasInscriptasUseCaseImpl.getMateriasInscriptas");
        ChequeraSerieMaterias serie = gateway.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new MateriasInscriptasException(facultadId, tipoChequeraId, chequeraSerieId));
        TipoChequeraMaterias tipoChequera = gateway.findTipoChequera(serie.tipoChequeraId())
                .orElseThrow(() -> new IllegalStateException("No existe el tipo de chequera " + serie.tipoChequeraId()));
        if (!esDeGrado(tipoChequera)) {
            return List.of();
        }
        List<MateriasEstado> fuentes = new ArrayList<>();
        fuentes.add(materiasDeSium(serie));
        fuentes.addAll(materiasDeGuarani(serie));
        return List.copyOf(fuentes);
    }

    private boolean esDeGrado(TipoChequeraMaterias tipoChequera) {
        return tipoChequera.grado() != null && tipoChequera.grado() == GRADO;
    }

    private MateriasEstado materiasDeSium(ChequeraSerieMaterias serie) {
        try {
            Optional<InscripcionMateriasSium> inscripcion = gateway.findInscripcionSium(
                    serie.facultadId(), serie.lectivoId(), serie.geograficaId(),
                    serie.personaId(), serie.documentoId());
            return inscripcion.map(this::conDatos).orElseGet(() -> sinDatos(EstadoMaterias.SIN_INSCRIPCION));
        } catch (RuntimeException e) {
            Integer status = e instanceof RestClientResponseException respuesta
                    ? respuesta.getStatusCode().value() : null;
            log.warn("Materias SIUM no disponibles: facultadId={} chequeraSerieId={} excepcion={} status={}",
                    serie.facultadId(), serie.chequeraSerieId(), e.getClass().getName(), status);
            return sinDatos(EstadoMaterias.NO_DISPONIBLE);
        }
    }

    private MateriasEstado conDatos(InscripcionMateriasSium inscripcion) {
        List<MateriaAgrupable> materias = inscripcion.materias().stream().map(this::aAgrupable).toList();
        return new MateriasEstado(FuenteMaterias.SIUM, EstadoMaterias.OK, inscripcion.curso(), inscripcion.plan(),
                inscripcion.carrera(), inscripcion.observaciones(), AgrupadorMaterias.agrupar(materias));
    }

    private MateriaAgrupable aAgrupable(MateriaCursadaSium materia) {
        PeriodoCursada periodo = materia.periodo() == null ? null : PeriodoCursada.desde(materia.periodo());
        return new MateriaAgrupable(materia.facultadId(), materia.planId(), materia.materiaId(), materia.nombre(),
                materia.curso(), periodo);
    }

    private List<MateriasEstado> materiasDeGuarani(ChequeraSerieMaterias serie) {
        try {
            var facultad = gateway.findFacultad(serie.facultadId())
                    .orElseThrow(() -> new IllegalStateException("No existe la facultad " + serie.facultadId()));
            if (facultad.guaraniResponsableAcademica() == null) return List.of();
            var lectivo = gateway.findLectivo(serie.lectivoId())
                    .orElseThrow(() -> new IllegalStateException("No existe el lectivo " + serie.lectivoId()));
            var inscripciones = gateway.findInscripcionesGuarani(serie.personaId().toPlainString(),
                    lectivo.fechaInicio().getYear(), facultad.guaraniResponsableAcademica());
            if (inscripciones.isEmpty()) return List.of(sinDatosGuarani(EstadoMaterias.SIN_INSCRIPCION));
            return inscripciones.stream().map(i -> conDatosGuarani(serie.facultadId(), i)).toList();
        } catch (RuntimeException e) {
            // Nunca registrar el mensaje, la URL, el cuerpo o la excepción como Throwable.
            Integer status = e instanceof feign.FeignException respuesta ? respuesta.status() : null;
            log.warn("Materias GUARANI no disponibles: facultadId={} chequeraSerieId={} excepcion={} status={}",
                    serie.facultadId(), serie.chequeraSerieId(), e.getClass().getName(), status);
            return List.of(sinDatosGuarani(EstadoMaterias.NO_DISPONIBLE));
        }
    }

    private MateriasEstado conDatosGuarani(Integer facultadId, InscripcionGuaraniMaterias inscripcion) {
        var materias = inscripcion.materias().stream().map(m -> new MateriaAgrupable(
                facultadId, inscripcion.planVersion(), m.actividadCodigo(), m.nombre(), m.curso(),
                periodoGuarani(m.periodo()), m.periodoLectivo())).toList();
        return new MateriasEstado(FuenteMaterias.GUARANI, EstadoMaterias.OK, inscripcion.cursoInscripcion(),
                "Versión " + inscripcion.planVersion(), inscripcion.carrera(), null,
                AgrupadorMaterias.agrupar(materias, Comparator.nullsLast(Comparator.naturalOrder())));
    }

    private PeriodoCursada periodoGuarani(String periodo) {
        return switch (periodo) {
            case "ANUAL" -> PeriodoCursada.ANUAL;
            case "PRIMER_SEMESTRE" -> PeriodoCursada.PRIMER_SEMESTRE;
            case "SEGUNDO_SEMESTRE" -> PeriodoCursada.SEGUNDO_SEMESTRE;
            case "OTRO" -> null;
            case null -> null;
            default -> throw new IllegalArgumentException("Período Guaraní fuera del contrato");
        };
    }

    private MateriasEstado sinDatosGuarani(EstadoMaterias estado) {
        return new MateriasEstado(FuenteMaterias.GUARANI, estado, null, null, null, null, List.of());
    }

    private MateriasEstado sinDatos(EstadoMaterias estado) {
        return new MateriasEstado(FuenteMaterias.SIUM, estado, null, null, null, null, List.of());
    }
}

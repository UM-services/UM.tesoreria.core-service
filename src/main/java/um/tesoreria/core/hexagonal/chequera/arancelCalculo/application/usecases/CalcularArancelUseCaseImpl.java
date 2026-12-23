package um.tesoreria.core.hexagonal.chequera.arancelCalculo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculo;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculoSemestre;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInput;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInputMateria;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.CalcularArancelCommand;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.PeriodoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.application.exception.ArancelCalculoException;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ChequeraSerieArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.FacultadArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.GuaraniUbicacionArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.LectivoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoChequeraArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.in.CalcularArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out.ArancelCalculoGateway;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out.GuaraniArancelPort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Cálculo de sólo lectura del tipo de arancel por semestre.
 *
 * <p>No escribe en chequeras, series ni cuotas. Los datos vienen de Guaraní y la
 * decisión (curso, cantidad, límite y tipo) se toma acá.</p>
 */
@Component
@RequiredArgsConstructor
public class CalcularArancelUseCaseImpl implements CalcularArancelUseCase {

    private final ArancelCalculoGateway gateway;
    private final GuaraniArancelPort guaraniArancelPort;

    @Override
    public ArancelCalculo calcular(CalcularArancelCommand command) {
        ChequeraSerieArancel serie = gateway.findSerieByUnique(
                        command.facultadId(), command.tipoChequeraId(), command.chequeraSerieId())
                .orElseThrow(() -> new ArancelCalculoException("Cannot find ChequeraSerie "
                        + command.facultadId() + "/" + command.tipoChequeraId() + "/" + command.chequeraSerieId()));
        TipoChequeraArancel tipoChequera = gateway.findTipoChequera(serie.tipoChequeraId())
                .orElseThrow(() -> new IllegalStateException("No existe el tipo de chequera " + serie.tipoChequeraId()));
        if (tipoChequera.grado() == null || tipoChequera.grado() != 1) {
            throw new IllegalArgumentException("El cálculo de arancel sólo aplica a chequeras de grado");
        }

        FacultadArancel facultad = gateway.findFacultad(serie.facultadId())
                .orElseThrow(() -> new IllegalStateException("No existe la facultad " + serie.facultadId()));
        LectivoArancel lectivo = gateway.findLectivo(serie.lectivoId())
                .orElseThrow(() -> new IllegalStateException("No existe el lectivo " + serie.lectivoId()));
        if (lectivo.fechaInicio() == null) {
            throw new IllegalArgumentException("El lectivo no tiene fecha de inicio");
        }
        if (serie.personaId() == null) {
            throw new IllegalArgumentException("La serie no tiene persona");
        }

        List<String> advertencias = new ArrayList<>();
        Integer ubicacionId = resolverUbicacion(serie.geograficaId(), advertencias);
        return calcular(serie.personaId().toPlainString(), lectivo.fechaInicio().getYear(),
                facultad.guaraniResponsableAcademica(), ubicacionId, null, advertencias);
    }

    @Override
    public ArancelCalculo calcularAlumno(String documento, Integer anioAcademico,
                                         Integer responsableAcademicaId, Integer ubicacionId,
                                         Integer planVersion) {
        return calcular(documento, anioAcademico, responsableAcademicaId, ubicacionId, planVersion,
                new ArrayList<>());
    }

    private ArancelCalculo calcular(String documento, Integer anioAcademico,
                                    Integer responsableAcademicaId, Integer ubicacionId,
                                    Integer planVersion, List<String> advertencias) {
        if (documento == null || anioAcademico == null) {
            throw new IllegalArgumentException("Faltan documento o año académico");
        }
        ArancelInput input = guaraniArancelPort.getInput(
                documento, anioAcademico, responsableAcademicaId, ubicacionId, planVersion);
        if (input.advertencias() != null) {
            advertencias.addAll(input.advertencias());
        }

        ArancelCalculoSemestre semestre1 = calcularSemestre(
                input.materias(), input.planMaterias(), PeriodoArancel.PRIMER_SEMESTRE, advertencias);
        ArancelCalculoSemestre semestre2 = calcularSemestre(
                input.materias(), input.planMaterias(), PeriodoArancel.SEGUNDO_SEMESTRE, advertencias);

        return ArancelCalculo.builder()
                .semestre1(semestre1)
                .semestre2(semestre2)
                .advertencias(List.copyOf(new LinkedHashSet<>(advertencias)))
                .build();
    }

    private Integer resolverUbicacion(Integer geograficaId, List<String> advertencias) {
        if (geograficaId == null) {
            return null;
        }
        List<Integer> ubicaciones = gateway.findAllGuaraniUbicaciones().stream()
                .filter(ubicacion -> Objects.equals(ubicacion.geograficaId(), geograficaId))
                .map(GuaraniUbicacionArancel::ubicacion)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ubicaciones.size() > 1) {
            advertencias.add("Hay más de una sede Guaraní para la geográfica " + geograficaId
                    + "; no se filtra por ubicación");
            return null;
        }
        return ubicaciones.isEmpty() ? null : ubicaciones.get(0);
    }

    private ArancelCalculoSemestre calcularSemestre(List<ArancelInputMateria> materias,
                                                     List<ArancelInputMateria> planMaterias,
                                                     PeriodoArancel semestre,
                                                     List<String> advertencias) {
        List<ArancelInputMateria> cursadas = materias == null ? List.of() : materias.stream()
                .filter(Objects::nonNull)
                .filter(materia -> materia.anioPlan() != null)
                .filter(materia -> materia.periodo() != null && materia.periodo() != PeriodoArancel.OTRO)
                .filter(materia -> semestre == PeriodoArancel.PRIMER_SEMESTRE
                        ? materia.periodo().sumaEnPrimerSemestre()
                        : materia.periodo().sumaEnSegundoSemestre())
                .toList();

        int cursa = cursadas.size();
        Map<Integer, Long> aportes = cursadas.stream()
                .collect(Collectors.groupingBy(ArancelInputMateria::anioPlan, Collectors.counting()));
        Integer curso = aportes.entrySet().stream()
                .max(Comparator.comparingLong(Map.Entry<Integer, Long>::getValue)
                        .thenComparingInt(Map.Entry::getKey))
                .map(Map.Entry::getKey)
                .orElse(null);

        int cantidad = 0;
        if (curso != null) {
            List<ArancelInputMateria> planCurso = (planMaterias == null ? List.<ArancelInputMateria>of() : planMaterias)
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(materia -> Objects.equals(materia.anioPlan(), curso))
                    .filter(materia -> materia.periodo() != null && materia.periodo() != PeriodoArancel.OTRO)
                    .filter(materia -> semestre == PeriodoArancel.PRIMER_SEMESTRE
                            ? materia.periodo().sumaEnPrimerSemestre()
                            : materia.periodo().sumaEnSegundoSemestre())
                    .toList();
            Set<String> ids = planCurso.stream()
                    .map(ArancelInputMateria::materiaId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            cantidad = ids.isEmpty() ? planCurso.size() : ids.size();
        }

        int limite = (cantidad + 1) / 2;
        TipoArancel tipo = (cantidad == 0 || cursa == 0)
                ? TipoArancel.SIN_DATOS
                : (cursa >= limite ? TipoArancel.COMPLETO : TipoArancel.PARCIAL);
        if (cantidad == 0 || cursa == 0) {
            advertencias.add("Sin datos suficientes para el semestre " + semestre.name());
        }

        return ArancelCalculoSemestre.builder()
                .curso(curso)
                .cantidad(cantidad)
                .cursa(cursa)
                .limite(limite)
                .tipo(tipo)
                .build();
    }
}

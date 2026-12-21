package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.application.exception.MateriasInscriptasException;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.ChequeraSerieMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.CursoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.EstadoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FacultadMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FuenteMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.InscripcionMateriasSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaCursadaSium;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriaInscripta;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriasEstado;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.PeriodoCursada;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.PeriodoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.TipoChequeraMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.ports.out.MateriasInscriptasGateway;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetMateriasInscriptasUseCaseImplTest {

    private static final BigDecimal PERSONA = new BigDecimal("30123456");
    private static final Integer DOCUMENTO = 2;

    private MateriasInscriptasGateway gateway;
    private GetMateriasInscriptasUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        gateway = mock(MateriasInscriptasGateway.class);
        useCase = new GetMateriasInscriptasUseCaseImpl(gateway);
        when(gateway.findSerieByUnique(1, 2, 12345L)).thenReturn(Optional.of(serie()));
        when(gateway.findTipoChequera(2)).thenReturn(Optional.of(tipo((byte) 1)));
        when(gateway.findFacultad(1)).thenReturn(Optional.of(new FacultadMaterias(1, null)));
    }

    @Test
    void enrollmentBecomesSiumOkWithTranslatedPeriods() {
        when(gateway.findInscripcionSium(1, 37, 4, PERSONA, DOCUMENTO)).thenReturn(Optional.of(new InscripcionMateriasSium(
                5, "Plan 2016", "Carrera X", "obs", List.of(
                materia("A", 1, 0), materia("B", 1, 1), materia("C", 1, 2), materia("D", 2, 3),
                materia("E", 3, null), materia("F", null, 1)))));

        List<MateriasEstado> result = useCase.getMateriasInscriptas(1, 2, 12345L);

        assertThat(result).containsExactly(new MateriasEstado(FuenteMaterias.SIUM, EstadoMaterias.OK, 5, "Plan 2016",
                "Carrera X", "obs", List.of(
                new CursoMaterias(1, List.of(
                        new PeriodoMaterias(PeriodoCursada.ANUAL, List.of(new MateriaInscripta("A", "N-A"))),
                        new PeriodoMaterias(PeriodoCursada.PRIMER_SEMESTRE, List.of(new MateriaInscripta("B", "N-B"))),
                        new PeriodoMaterias(PeriodoCursada.SEGUNDO_SEMESTRE, List.of(new MateriaInscripta("C", "N-C"))))),
                new CursoMaterias(2, List.of(
                        new PeriodoMaterias(PeriodoCursada.SIN_PERIODO, List.of(new MateriaInscripta("D", "N-D"))))),
                new CursoMaterias(null, List.of(
                        new PeriodoMaterias(PeriodoCursada.SIN_PERIODO, List.of(
                                new MateriaInscripta("E", "N-E"), new MateriaInscripta("F", "N-F"))))))));
    }

    @Test
    void facultyReceivesTheSerieData() {
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any())).thenReturn(Optional.empty());

        useCase.getMateriasInscriptas(1, 2, 12345L);

        verify(gateway).findInscripcionSium(1, 37, 4, PERSONA, DOCUMENTO);
    }

    @ParameterizedTest
    @MethodSource("notGradeClasses")
    void nonGradeChequeraReturnsEmptyWithoutCallingFaculty(TipoChequeraMaterias tipo) {
        when(gateway.findTipoChequera(2)).thenReturn(Optional.of(tipo));

        assertThat(useCase.getMateriasInscriptas(1, 2, 12345L)).isEmpty();

        verify(gateway, never()).findInscripcionSium(any(), any(), any(), any(), any());
    }

    static Stream<TipoChequeraMaterias> notGradeClasses() {
        return Stream.of(tipo(null), tipo((byte) 0), tipo((byte) 2));
    }

    @Test
    void emptyEnrollmentIsSinInscripcion() {
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any())).thenReturn(Optional.empty());

        assertThat(useCase.getMateriasInscriptas(1, 2, 12345L)).containsExactly(
                new MateriasEstado(FuenteMaterias.SIUM, EstadoMaterias.SIN_INSCRIPCION, null, null, null, null, List.of()));
    }

    @ParameterizedTest
    @MethodSource("facultyFailures")
    void facultyFailureIsNoDisponible(RuntimeException failure) {
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any())).thenThrow(failure);

        assertThat(useCase.getMateriasInscriptas(1, 2, 12345L)).containsExactly(
                new MateriasEstado(FuenteMaterias.SIUM, EstadoMaterias.NO_DISPONIBLE, null, null, null, null, List.of()));
    }

    static Stream<RuntimeException> facultyFailures() {
        return Stream.of(
                HttpServerErrorException.create(HttpStatus.INTERNAL_SERVER_ERROR, "x", HttpHeaders.EMPTY, new byte[0], null),
                new ResourceAccessException("timeout", new IOException("lento")),
                new IllegalArgumentException("Facultad apiserver is null or empty"));
    }

    @Test
    void malformedEnrollmentFailingInGroupingIsNoDisponible() {
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any())).thenReturn(Optional.of(new InscripcionMateriasSium(
                5, "P", "C", null, List.of(materia(null, 1, 0), materia("B", 1, 0)))));

        assertThat(useCase.getMateriasInscriptas(1, 2, 12345L)).extracting(MateriasEstado::estado)
                .containsExactly(EstadoMaterias.NO_DISPONIBLE);
    }

    @Test
    void warningCarriesTheSafeFieldsOnly() {
        var failure = HttpServerErrorException.create(HttpStatus.BAD_GATEWAY,
                "mensaje-secreto http://10.0.0.7:8080/pendienteinfo/info/1/37/4/30123456/2", HttpHeaders.EMPTY,
                "cuerpo-secreto 30123456".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any())).thenThrow(failure);

        try (var logs = new LogCapture(GetMateriasInscriptasUseCaseImpl.class)) {
            useCase.getMateriasInscriptas(1, 2, 12345L);

            assertThat(logs.warnings()).hasSize(1).allSatisfy(event -> {
                assertThat(event.getFormattedMessage())
                        .contains("facultadId=1", "chequeraSerieId=12345", "HttpServerErrorException$BadGateway", "status=502")
                        .doesNotContain("mensaje-secreto", "cuerpo-secreto", "http://", "10.0.0.7", "30123456");
                assertThat(event.getThrowableProxy()).isNull();
                assertThat(event.getArgumentArray()).doesNotContain(failure);
            });
        }
    }

    @Test
    void warningWithoutHttpResponseHasNullStatus() {
        when(gateway.findInscripcionSium(any(), any(), any(), any(), any()))
                .thenThrow(new ResourceAccessException("I/O error", new IOException("lento")));

        try (var logs = new LogCapture(GetMateriasInscriptasUseCaseImpl.class)) {
            useCase.getMateriasInscriptas(1, 2, 12345L);

            assertThat(logs.warnings()).singleElement().satisfies(event ->
                    assertThat(event.getFormattedMessage()).contains("ResourceAccessException", "status=null"));
        }
    }

    @Test
    void missingChequeraPropagatesWithoutFurtherCalls() {
        when(gateway.findSerieByUnique(9, 9, 9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getMateriasInscriptas(9, 9, 9L))
                .isInstanceOf(MateriasInscriptasException.class);

        verify(gateway, never()).findTipoChequera(any());
        verify(gateway, never()).findInscripcionSium(any(), any(), any(), any(), any());
    }

    private static ChequeraSerieMaterias serie() {
        return new ChequeraSerieMaterias(1, 2, 12345L, 37, 4, PERSONA, DOCUMENTO);
    }

    private static TipoChequeraMaterias tipo(Byte grado) {
        return new TipoChequeraMaterias(2, grado);
    }

    private static MateriaCursadaSium materia(String id, Integer curso, Integer periodo) {
        return new MateriaCursadaSium(1, 9, id, id == null ? null : "N-" + id, curso, periodo);
    }
}

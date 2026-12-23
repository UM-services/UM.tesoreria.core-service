package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.service.TesoreriaEstadoFacultadService;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.Legajo;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.FindLegajoByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudaExamen;
import um.tesoreria.core.hexagonal.setup.application.service.SetupService;
import um.tesoreria.core.hexagonal.setup.domain.model.Setup;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetDeudaExamenUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final BigDecimal PERSONA_ID = new BigDecimal("1001");
    private static final Integer DOCUMENTO_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;
    private static final Integer ALTERNATIVA_ID = 1;
    private static final Integer PRODUCTO_MATRICULA = 2;
    private static final Integer PRODUCTO_ARANCEL = 3;
    private static final Integer LECTIVO_ACTUAL = 37;
    private static final Integer LECTIVO_ANTERIOR = 36;
    private static final OffsetDateTime FECHA_EXAMEN = OffsetDateTime.parse("2026-12-31T21:00:00-03:00");

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final SetupService setupService = mock(SetupService.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final LectivoService lectivoService = mock(LectivoService.class);
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService =
            mock(TesoreriaEstadoFacultadService.class);
    private final FindLegajoByUniqueUseCase findLegajoByUniqueUseCase = mock(FindLegajoByUniqueUseCase.class);

    private final GetDeudaExamenUseCaseImpl useCase = new GetDeudaExamenUseCaseImpl(
            chequeraSerieService, setupService, chequeraCuotaService, lectivoService,
            tesoreriaEstadoFacultadService, findLegajoByUniqueUseCase);

    @BeforeEach
    void setUp() {
        ChequeraSerie serie = serie(LECTIVO_ACTUAL);
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of(serie));
        when(lectivoService.findByFecha(any())).thenReturn(Lectivo.builder().lectivoId(LECTIVO_ACTUAL).build());
        when(setupService.findLastOrFail()).thenReturn(Setup.builder().cuotasPermitidas(0).build());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.empty());

        ChequeraCuota cuota = mock(ChequeraCuota.class);
        when(cuota.getImporte1()).thenReturn(new BigDecimal("100"));
        when(chequeraCuotaService.findAllDebidasByProducto(eq(FACULTAD_ID), eq(TIPO_CHEQUERA_ID),
                eq(CHEQUERA_SERIE_ID), eq(ALTERNATIVA_ID), anyInt(), any()))
                .thenAnswer(invocation -> {
                    Integer productoId = invocation.getArgument(4);
                    return PRODUCTO_ARANCEL.equals(productoId) ? List.of(cuota) : List.of();
                });
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 1, OffsetDateTime.parse("2026-12-31T00:00:00Z")));
    }

    @Test
    void habilitaConDeudaRealCuandoLaFechaTopeEsElDiaDelExamen() {
        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isTrue();
        assertThat(deuda.getHabilitadoTesoreria()).isTrue();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1);
    }

    @Test
    void noHabilitaCuandoLaFechaTopeYaVencio() {
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 1, OffsetDateTime.parse("2026-12-30T00:00:00Z")));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
    }

    @Test
    void noHabilitaSiLaFechaTopeEsNula() {
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 1, null));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    @Test
    void noHabilitaSiManualEsCero() {
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 0, OffsetDateTime.parse("2026-12-31T00:00:00Z")));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    @Test
    void noMarcadoConSerieActualNoConsultaChequeraUnicaNiLegajo() {
        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
        verify(chequeraSerieService, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
        verify(findLegajoByUniqueUseCase, never()).findByFacultadIdAndPersonaIdAndDocumentoId(
                any(), any(), any());
    }

    @Test
    void marcadoConSerieActualUsaSoloSerieActualSinConsultarLegajo() {
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
        verify(chequeraSerieService, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
        verify(findLegajoByUniqueUseCase, never()).findByFacultadIdAndPersonaIdAndDocumentoId(
                any(), any(), any());
    }

    @Test
    void noMarcadoSinSerieActualMantieneFallback() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 0)));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
        verify(chequeraSerieService, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
    }

    @Test
    void sinCarreraEnLegajoMantieneFallback() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(Legajo.builder().carrera(null).build()));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        verify(chequeraSerieService, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
    }

    @Test
    void marcadoSinSerieActualUsaSerieAnteriorSinDeuda() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(chequeraCuotaService.findAllDebidasByProducto(any(), any(), any(), any(), anyInt(), any()))
                .thenReturn(List.of());
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 0, null));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isTrue();
        assertThat(deuda.getMatriculaPagada()).isTrue();
        assertThat(deuda.getCuotasAdeudadas()).isZero();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("0");
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    @Test
    void marcadoSinSerieActualConArancelVencidoNoAutoriza() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 0, null));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isTrue();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
    }

    @Test
    void marcadoSinSerieActualConMatriculaImpagaNoAutoriza() {
        ChequeraCuota matricula = mock(ChequeraCuota.class);
        when(matricula.getImporte1()).thenReturn(new BigDecimal("50"));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(chequeraCuotaService.findAllDebidasByProducto(eq(FACULTAD_ID), eq(TIPO_CHEQUERA_ID),
                eq(CHEQUERA_SERIE_ID), eq(ALTERNATIVA_ID), anyInt(), any()))
                .thenAnswer(invocation -> {
                    Integer productoId = invocation.getArgument(4);
                    return PRODUCTO_MATRICULA.equals(productoId) ? List.of(matricula) : List.of();
                });
        when(tesoreriaEstadoFacultadService.findByUnique(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(estadoManual((byte) 0, null));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isZero();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("50");
    }

    @Test
    void marcadoSinSerieActualConFechaTopeVigenteHabilita() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(chequeraCuotaService.findAllDebidasByProducto(any(), any(), any(), any(), anyInt(), any()))
                .thenReturn(List.of());

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isTrue();
        assertThat(deuda.getMatriculaPagada()).isTrue();
        assertThat(deuda.getHabilitadoTesoreria()).isTrue();
        assertThat(deuda.getCuotasAdeudadas()).isZero();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("0");
    }

    @Test
    void marcadoSinSerieActualNiAnteriorMantieneFallback() {
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(Optional.of(legajoConFlag((byte) 1)));
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    private ChequeraSerie serie(Integer lectivoId) {
        return ChequeraSerie.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .lectivoId(lectivoId)
                .alternativaId(ALTERNATIVA_ID)
                .build();
    }

    private Legajo legajoConFlag(Byte flag) {
        Carrera carrera = new Carrera();
        carrera.setChequeraunica(flag);
        return Legajo.builder()
                .facultadId(FACULTAD_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .carrera(carrera)
                .build();
    }

    private TesoreriaEstadoFacultad estadoManual(byte manual, OffsetDateTime fechaTope) {
        return TesoreriaEstadoFacultad.builder()
                .tesoreriaEstadoId(10L)
                .facultadId(FACULTAD_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .manual(manual)
                .fechaTope(fechaTope)
                .build();
    }
}

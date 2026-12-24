package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudaExamen;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraCuota;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaEstadoTesoreria;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLectivo;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaSetup;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaCuotaGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaReferenciaGateway;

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

    private final PersonaChequeraGateway chequeraGateway = mock(PersonaChequeraGateway.class);
    private final PersonaCuotaGateway cuotaGateway = mock(PersonaCuotaGateway.class);
    private final PersonaReferenciaGateway referenciaGateway = mock(PersonaReferenciaGateway.class);

    private final GetDeudaExamenUseCaseImpl useCase = new GetDeudaExamenUseCaseImpl(
            chequeraGateway, cuotaGateway, referenciaGateway);

    @BeforeEach
    void setUp() {
        PersonaChequeraSerie serie = serie(LECTIVO_ACTUAL);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of(serie));
        when(referenciaGateway.findLectivoByFecha(any()))
                .thenReturn(PersonaLectivo.builder().lectivoId(LECTIVO_ACTUAL).build());
        when(referenciaGateway.findLastSetupOrFail())
                .thenReturn(PersonaSetup.builder().cuotasPermitidas(0).build());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(false);

        PersonaChequeraCuota cuota = PersonaChequeraCuota.builder()
                .importe1(new BigDecimal("100"))
                .build();
        when(cuotaGateway.findAllDebidasByProducto(eq(FACULTAD_ID), eq(TIPO_CHEQUERA_ID),
                eq(CHEQUERA_SERIE_ID), eq(ALTERNATIVA_ID), anyInt(), any()))
                .thenAnswer(invocation -> {
                    Integer productoId = invocation.getArgument(4);
                    return PRODUCTO_ARANCEL.equals(productoId) ? List.of(cuota) : List.of();
                });
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 1, OffsetDateTime.parse("2026-12-31T00:00:00Z"))));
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
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 1, OffsetDateTime.parse("2026-12-30T00:00:00Z"))));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
    }

    @Test
    void noHabilitaSiLaFechaTopeEsNula() {
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 1, null)));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    @Test
    void noHabilitaSiManualEsCero() {
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 0, OffsetDateTime.parse("2026-12-31T00:00:00Z"))));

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
        verify(chequeraGateway, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
        verify(referenciaGateway, never()).esCarreraChequeraUnica(
                any(), any(), any());
    }

    @Test
    void marcadoConSerieActualUsaSoloSerieActualSinConsultarLegajo() {
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
        verify(chequeraGateway, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
        verify(referenciaGateway, never()).esCarreraChequeraUnica(
                any(), any(), any());
    }

    @Test
    void noMarcadoSinSerieActualMantieneFallback() {
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(false);

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
        verify(chequeraGateway, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
    }

    @Test
    void sinCarreraEnLegajoMantieneFallback() {
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(false);

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        verify(chequeraGateway, never()).findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                any(), any(), any(), any());
    }

    @Test
    void marcadoSinSerieActualUsaSerieAnteriorSinDeuda() {
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(cuotaGateway.findAllDebidasByProducto(any(), any(), any(), any(), anyInt(), any()))
                .thenReturn(List.of());
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 0, null)));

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
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 0, null)));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isTrue();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100");
    }

    @Test
    void marcadoSinSerieActualConMatriculaImpagaNoAutoriza() {
        PersonaChequeraCuota matricula = PersonaChequeraCuota.builder()
                .importe1(new BigDecimal("50"))
                .build();
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(cuotaGateway.findAllDebidasByProducto(eq(FACULTAD_ID), eq(TIPO_CHEQUERA_ID),
                eq(CHEQUERA_SERIE_ID), eq(ALTERNATIVA_ID), anyInt(), any()))
                .thenAnswer(invocation -> {
                    Integer productoId = invocation.getArgument(4);
                    return PRODUCTO_MATRICULA.equals(productoId) ? List.of(matricula) : List.of();
                });
        when(referenciaGateway.findTesoreriaEstado(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID))
                .thenReturn(Optional.of(estadoManual((byte) 0, null)));

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isZero();
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("50");
    }

    @Test
    void marcadoSinSerieActualConFechaTopeVigenteHabilita() {
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL))
                .thenReturn(List.of(serie(LECTIVO_ANTERIOR)));
        when(cuotaGateway.findAllDebidasByProducto(any(), any(), any(), any(), anyInt(), any()))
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
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());
        when(referenciaGateway.esCarreraChequeraUnica(FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID)).thenReturn(true);
        when(chequeraGateway.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, LECTIVO_ACTUAL)).thenReturn(List.of());

        DeudaExamen deuda = useCase.getDeudaExamenByFacultadAndPersona(
                FACULTAD_ID, PERSONA_ID, DOCUMENTO_ID, FECHA_EXAMEN);

        assertThat(deuda.getAutorizadoRendir()).isFalse();
        assertThat(deuda.getMatriculaPagada()).isFalse();
        assertThat(deuda.getCuotasAdeudadas()).isEqualTo(1000);
        assertThat(deuda.getImporteAdeudado()).isEqualByComparingTo("100000000");
        assertThat(deuda.getHabilitadoTesoreria()).isFalse();
    }

    private PersonaChequeraSerie serie(Integer lectivoId) {
        return PersonaChequeraSerie.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .lectivoId(lectivoId)
                .alternativaId(ALTERNATIVA_ID)
                .build();
    }

    private PersonaEstadoTesoreria estadoManual(byte manual, OffsetDateTime fechaTope) {
        return PersonaEstadoTesoreria.builder()
                .tesoreriaEstadoId(10L)
                .manual(manual)
                .fechaTope(fechaTope)
                .build();
    }
}

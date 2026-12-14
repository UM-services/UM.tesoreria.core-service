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
import um.tesoreria.core.hexagonal.personas.persona.domain.model.DeudaExamen;
import um.tesoreria.core.hexagonal.setup.application.service.SetupService;
import um.tesoreria.core.hexagonal.setup.domain.model.Setup;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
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
    private static final OffsetDateTime FECHA_EXAMEN = OffsetDateTime.parse("2026-12-31T21:00:00-03:00");

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final SetupService setupService = mock(SetupService.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final LectivoService lectivoService = mock(LectivoService.class);
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService =
            mock(TesoreriaEstadoFacultadService.class);

    private final GetDeudaExamenUseCaseImpl useCase = new GetDeudaExamenUseCaseImpl(
            chequeraSerieService, setupService, chequeraCuotaService, lectivoService,
            tesoreriaEstadoFacultadService);

    @BeforeEach
    void setUp() {
        ChequeraSerie serie = ChequeraSerie.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .alternativaId(ALTERNATIVA_ID)
                .build();
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(
                PERSONA_ID, DOCUMENTO_ID, FACULTAD_ID, 37)).thenReturn(List.of(serie));
        when(lectivoService.findByFecha(any())).thenReturn(Lectivo.builder().lectivoId(37).build());
        when(setupService.findLastOrFail()).thenReturn(Setup.builder().cuotasPermitidas(0).build());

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

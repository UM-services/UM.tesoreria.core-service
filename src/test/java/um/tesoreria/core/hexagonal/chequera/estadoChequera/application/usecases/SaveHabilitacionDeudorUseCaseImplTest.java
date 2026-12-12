package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.HabilitacionDeudorException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudorSolicitud;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.service.TesoreriaEstadoFacultadService;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SaveHabilitacionDeudorUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;
    private static final BigDecimal PERSONA_ID = new BigDecimal("1001");

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final CalculateDeudaUseCase calculateDeudaUseCase = mock(CalculateDeudaUseCase.class);
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService =
            mock(TesoreriaEstadoFacultadService.class);

    private final SaveHabilitacionDeudorUseCaseImpl useCase = new SaveHabilitacionDeudorUseCaseImpl(
            chequeraSerieService, calculateDeudaUseCase, tesoreriaEstadoFacultadService);

    @BeforeEach
    void setUp() {
        ChequeraSerie serie = ChequeraSerie.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(PERSONA_ID)
                .documentoId(2)
                .alternativaId(1)
                .build();
        when(chequeraSerieService.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(serie);
        DeudaChequeraDto deuda = new DeudaChequeraDto();
        deuda.setDeuda(new BigDecimal("1500.50"));
        when(calculateDeudaUseCase.calculateDeudaExtended(serie)).thenReturn(deuda);
    }

    @Test
    void calculaLaDeudaYEnviaElEstadoALaFacultad() {
        TesoreriaEstadoFacultad guardado = TesoreriaEstadoFacultad.builder()
                .tesoreriaEstadoId(10L)
                .facultadId(FACULTAD_ID)
                .personaId(PERSONA_ID)
                .documentoId(2)
                .deuda(new BigDecimal("1500.50"))
                .manual((byte) 1)
                .observaciones("autorizado")
                .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .uuid("abc")
                .build();
        when(tesoreriaEstadoFacultadService.save(any(TesoreriaEstadoFacultad.class))).thenReturn(guardado);

        HabilitacionDeudor result = useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, LocalDate.of(2026, 12, 31), "  autorizado  "));

        assertThat(result.existe()).isTrue();
        assertThat(result.tesoreriaEstadoId()).isEqualTo(10L);
        assertThat(result.deudaActual()).isEqualByComparingTo("1500.50");
        assertThat(result.manual()).isTrue();
        assertThat(result.fechaTope()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(result.observaciones()).isEqualTo("autorizado");

        ArgumentCaptor<TesoreriaEstadoFacultad> captor = ArgumentCaptor.forClass(TesoreriaEstadoFacultad.class);
        verify(tesoreriaEstadoFacultadService).save(captor.capture());
        assertThat(captor.getValue().getDeuda()).isEqualByComparingTo("1500.50");
        assertThat(captor.getValue().getManual()).isEqualTo((byte) 1);
        assertThat(captor.getValue().getObservaciones()).isEqualTo("autorizado");
        assertThat(captor.getValue().getFechaTope()).isEqualTo(OffsetDateTime.parse("2026-12-31T00:00:00Z"));
    }

    @Test
    void guardaManualCeroAlDeshabilitar() {
        TesoreriaEstadoFacultad guardado = TesoreriaEstadoFacultad.builder()
                .tesoreriaEstadoId(10L)
                .manual((byte) 0)
                .observaciones("se quita")
                .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .build();
        when(tesoreriaEstadoFacultadService.save(any(TesoreriaEstadoFacultad.class))).thenReturn(guardado);

        HabilitacionDeudor result = useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(false, LocalDate.of(2026, 12, 31), "se quita"));

        assertThat(result.manual()).isFalse();
    }

    @Test
    void rechazaObservacionesVaciasSinLlamarALaFacultad() {
        assertThatThrownBy(() -> useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, LocalDate.of(2026, 12, 31), "  ")))
                .isInstanceOf(HabilitacionDeudorException.class)
                .hasMessageContaining("OBSERVACIONES");
        verifyNoInteractions(tesoreriaEstadoFacultadService);
    }

    @Test
    void rechazaFechaNula() {
        assertThatThrownBy(() -> useCase.save(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new HabilitacionDeudorSolicitud(true, null, "observación")))
                .isInstanceOf(HabilitacionDeudorException.class)
                .hasMessageContaining("Fecha");
        verifyNoInteractions(tesoreriaEstadoFacultadService);
    }
}

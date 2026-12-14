package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.service.TesoreriaEstadoFacultadService;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindHabilitacionDeudorUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;
    private static final BigDecimal PERSONA_ID = new BigDecimal("1001");

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final CalculateDeudaUseCase calculateDeudaUseCase = mock(CalculateDeudaUseCase.class);
    private final TesoreriaEstadoFacultadService tesoreriaEstadoFacultadService =
            mock(TesoreriaEstadoFacultadService.class);

    private final FindHabilitacionDeudorUseCaseImpl useCase = new FindHabilitacionDeudorUseCaseImpl(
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
    void devuelveElEstadoExistenteYLaDeudaActual() {
        TesoreriaEstadoFacultad estado = TesoreriaEstadoFacultad.builder()
                .tesoreriaEstadoId(10L)
                .facultadId(FACULTAD_ID)
                .personaId(PERSONA_ID)
                .documentoId(2)
                .deuda(new BigDecimal("100"))
                .manual((byte) 1)
                .observaciones("autorizado")
                .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .build();
        when(tesoreriaEstadoFacultadService.findOptionalByUnique(FACULTAD_ID, PERSONA_ID, 2))
                .thenReturn(Optional.of(estado));

        HabilitacionDeudor result = useCase.find(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);

        assertThat(result.existe()).isTrue();
        assertThat(result.tesoreriaEstadoId()).isEqualTo(10L);
        assertThat(result.deudaActual()).isEqualByComparingTo("1500.50");
        assertThat(result.manual()).isTrue();
        assertThat(result.fechaTope()).isEqualTo(LocalDate.of(2026, 12, 31));
        assertThat(result.observaciones()).isEqualTo("autorizado");
    }

    @Test
    void devuelveDefaultsCuandoNoHayHabilitacion() {
        when(tesoreriaEstadoFacultadService.findOptionalByUnique(FACULTAD_ID, PERSONA_ID, 2))
                .thenReturn(Optional.empty());

        HabilitacionDeudor result = useCase.find(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);

        assertThat(result.existe()).isFalse();
        assertThat(result.tesoreriaEstadoId()).isNull();
        assertThat(result.deudaActual()).isEqualByComparingTo("1500.50");
        assertThat(result.manual()).isFalse();
        assertThat(result.fechaTope()).isNull();
        assertThat(result.observaciones()).isEmpty();
    }
}

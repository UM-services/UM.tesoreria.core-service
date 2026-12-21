package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionDeudor;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindHabilitacionDeudorUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;
    private static final BigDecimal PERSONA_ID = new BigDecimal("1001");

    private final EstadoChequeraGateway gateway = mock(EstadoChequeraGateway.class);
    private final FindHabilitacionDeudorUseCaseImpl useCase = new FindHabilitacionDeudorUseCaseImpl(gateway);

    @BeforeEach
    void setUp() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(ChequeraSerieEstado.builder()
                        .facultadId(FACULTAD_ID)
                        .tipoChequeraId(TIPO_CHEQUERA_ID)
                        .chequeraSerieId(CHEQUERA_SERIE_ID)
                        .personaId(PERSONA_ID)
                        .documentoId(2)
                        .build()));
        when(gateway.calcularDeuda(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(new BigDecimal("1500.50"));
    }

    @Test
    void devuelveElEstadoExistenteYLaDeudaActual() {
        when(gateway.findHabilitacion(FACULTAD_ID, PERSONA_ID, 2))
                .thenReturn(Optional.of(HabilitacionTesoreriaEstado.builder()
                        .tesoreriaEstadoId(10L)
                        .manual((byte) 1)
                        .observaciones("autorizado")
                        .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                        .build()));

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
        when(gateway.findHabilitacion(FACULTAD_ID, PERSONA_ID, 2)).thenReturn(Optional.empty());

        HabilitacionDeudor result = useCase.find(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);

        assertThat(result.existe()).isFalse();
        assertThat(result.tesoreriaEstadoId()).isNull();
        assertThat(result.deudaActual()).isEqualByComparingTo("1500.50");
        assertThat(result.manual()).isFalse();
        assertThat(result.fechaTope()).isNull();
        assertThat(result.observaciones()).isEmpty();
    }

    @Test
    void fallaSiLaChequeraNoExiste() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, 999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.find(FACULTAD_ID, TIPO_CHEQUERA_ID, 999L))
                .isInstanceOf(ChequeraSerieEstadoException.class)
                .hasMessage("Cannot find ChequeraSerie 1/2/999");
    }
}

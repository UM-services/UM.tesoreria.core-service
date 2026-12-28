package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieArancelTipo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieGeografica;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivoDatos;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.CuotaPendiente;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByNumberUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChequeraSerieResumenServiceTest {

    @Mock
    private GetChequeraSerieByNumberUseCase getChequeraSerieByNumberUseCase;
    @Mock
    private ChequeraSerieGateway gateway;

    private ChequeraSerieResumenService service;

    @BeforeEach
    void setUp() {
        service = new ChequeraSerieResumenService(getChequeraSerieByNumberUseCase, gateway);
        when(getChequeraSerieByNumberUseCase.getAllByNumber(6, 123L)).thenReturn(List.of(serie()));
        when(gateway.findCuotasPendientes(6, 2, 123L, 1)).thenReturn(List.of(
                new CuotaPendiente(new BigDecimal("50.00")), new CuotaPendiente(new BigDecimal("30.00"))));
        when(gateway.findBajaFecha(6, 2, 123L))
                .thenReturn(Optional.of(OffsetDateTime.parse("2026-03-15T00:00:00Z")));
    }

    @Test
    void enriqueceLaSerieConBajaYDeuda() {
        List<ChequeraSerieResumen> resumen = service.resumen(6, 123L);

        assertThat(resumen).hasSize(1);
        ChequeraSerieResumen fila = resumen.get(0);
        assertThat(fila.personaNombre()).isEqualTo("Pérez, Ana");
        assertThat(fila.facultadNombre()).isEqualTo("Ingeniería");
        assertThat(fila.tipoChequeraNombre()).isEqualTo("Grado");
        assertThat(fila.baja()).isTrue();
        assertThat(fila.cuotasDeuda()).isEqualTo(2);
        assertThat(fila.importeDeuda()).isEqualByComparingTo(new BigDecimal("80.00"));
    }

    @Test
    void marcaSinBajaCuandoNoExisteLaFila() {
        when(gateway.findBajaFecha(any(), any(), any())).thenReturn(Optional.empty());

        ChequeraSerieResumen fila = service.resumen(6, 123L).get(0);

        assertThat(fila.baja()).isFalse();
        assertThat(fila.bajaFecha()).isNull();
    }

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .chequeraId(1L)
                .facultadId(6)
                .tipoChequeraId(2)
                .chequeraSerieId(123L)
                .personaId(new BigDecimal("45719365"))
                .documentoId(12345678)
                .lectivoId(1)
                .alternativaId(1)
                .facultad(ChequeraSerieFacultad.builder().nombre("Ingeniería").build())
                .tipoChequera(ChequeraSerieTipoChequera.builder().nombre("Grado").build())
                .arancelTipo(ChequeraSerieArancelTipo.builder().descripcion("Arancel").build())
                .geografica(ChequeraSerieGeografica.builder().geograficaId(1).nombre("Centro").sinChequera((byte) 0).build())
                .lectivo(ChequeraSerieLectivoDatos.builder().nombre("2026").build())
                .persona(ChequeraSeriePersona.builder().apellido("Pérez").nombre("Ana").build())
                .build();
    }

}

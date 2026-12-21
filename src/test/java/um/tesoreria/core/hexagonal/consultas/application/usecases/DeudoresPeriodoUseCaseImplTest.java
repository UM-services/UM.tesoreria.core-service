package um.tesoreria.core.hexagonal.consultas.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaDeudaConsultaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeudoresPeriodoUseCaseImplTest {

    private final CuotaDeudaConsultaRepository repository = mock(CuotaDeudaConsultaRepository.class);
    private final DeudoresPeriodoUseCaseImpl useCase = new DeudoresPeriodoUseCaseImpl(repository);

    @Test
    void generaDetalleYResumenDelPeriodo() {
        when(repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                eq(1), eq(1), eq(2026), eq((byte) 0), eq((byte) 0), eq(BigDecimal.ZERO)))
                .thenReturn(List.of(cuota(1000), cuota(2000)));

        var detalle = useCase.generar(2026, 1, 1, true);
        var resumen = useCase.generar(2026, 1, 1, false);

        assertThat(detalle.getColumnas()).hasSize(10);
        assertThat(detalle.getFilas()).hasSize(3);
        assertThat(detalle.getFilas().get(2).get(0)).isEqualTo("TOTAL");
        assertThat(detalle.getFilas().get(2).get(9)).isEqualTo(BigDecimal.valueOf(3000));

        assertThat(resumen.getColumnas()).hasSize(9);
        assertThat(resumen.getFilas()).hasSize(2);
        assertThat(resumen.getFilas().get(0).get(7)).isEqualTo(2);
        assertThat(resumen.getFilas().get(0).get(8)).isEqualTo(BigDecimal.valueOf(3000));
        assertThat(resumen.getFilas().get(1).get(0)).isEqualTo("TOTAL");
    }

    private CuotaDeudaConsulta cuota(int importe) {
        return CuotaDeudaConsulta.builder()
                .facultadId(14)
                .facultadNombre("Facultad")
                .tipoChequeraId(38)
                .tipoChequeraNombre("Tipo")
                .chequeraSerieId(1L)
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .apellido("Pérez")
                .nombre("Ana")
                .lectivoNombre("Lectivo")
                .geograficaNombre("Sede 1")
                .mes(1)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-01-10T10:00:00-03:00"))
                .importe1(BigDecimal.valueOf(importe))
                .build();
    }
}

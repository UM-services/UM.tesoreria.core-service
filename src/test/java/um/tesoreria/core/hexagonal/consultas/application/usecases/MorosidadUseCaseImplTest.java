package um.tesoreria.core.hexagonal.consultas.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaDeudaConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaDeudaConsultaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MorosidadUseCaseImplTest {

    private final CuotaDeudaConsultaRepository repository = mock(CuotaDeudaConsultaRepository.class);
    private final MorosidadUseCaseImpl useCase = new MorosidadUseCaseImpl(repository);

    @Test
    void generaLaMorosidadMensualConTotal() {
        when(repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        eq(14), eq(1), eq(1), eq(2026), eq((byte) 0), eq((byte) 0), any(OffsetDateTime.class),
                        eq(BigDecimal.ZERO)))
                .thenReturn(List.of(cuota()));

        var reporte = useCase.mensual(14, 1, 2026, 1, 30);

        assertThat(reporte.getColumnas()).hasSize(11);
        assertThat(reporte.getFilas()).hasSize(2);
        assertThat(reporte.getFilas().get(0).get(0)).isEqualTo("Facultad");
        assertThat(reporte.getFilas().get(0).get(5)).isEqualTo("Pérez, Ana");
        assertThat(reporte.getFilas().get(0).get(9)).isEqualTo(60L);
        assertThat(reporte.getFilas().get(1).get(0)).isEqualTo("TOTAL");
        assertThat(reporte.getFilas().get(1).get(10)).isEqualTo(BigDecimal.valueOf(1000));
    }

    private CuotaDeudaConsulta cuota() {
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
                .vencimiento1(OffsetDateTime.now().minusDays(60))
                .importe1(BigDecimal.valueOf(1000))
                .build();
    }
}

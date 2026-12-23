package um.tesoreria.core.hexagonal.chequera.plantillaArancel.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaCuotaSource;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.out.PlantillaArancelGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlantillaArancelServiceTest {
    @Test
    void calculaLosImportesConElPorcentajeYConservaLosOriginales() {
        PlantillaArancelGateway gateway = mock(PlantillaArancelGateway.class);
        OffsetDateTime venc = OffsetDateTime.parse("2026-03-10T00:00:00Z");
        when(gateway.findCuotas(2, 10, 3)).thenReturn(List.of(new PlantillaCuotaSource(1, 2, 3, 4, 2026,
                venc, new BigDecimal("100.00"), venc.plusDays(5), new BigDecimal("200.00"),
                venc.plusDays(10), new BigDecimal("300.00"))));
        when(gateway.findPorcentaje(7, 1)).thenReturn(new BigDecimal("50"));
        PlantillaArancelService service = new PlantillaArancelService(gateway);

        var result = service.findAllByPlantilla(2, 10, 3, 7);

        assertThat(result).hasSize(1);
        var row = result.getFirst();
        assertThat(row.getFacultadId()).isEqualTo(2);
        assertThat(row.getTipochequeraId()).isEqualTo(3);
        assertThat(row.getAranceltipoId()).isEqualTo(7);
        assertThat(row.getProductoId()).isEqualTo(1);
        assertThat(row.getImporte1()).isEqualByComparingTo("50");
        assertThat(row.getImporte2()).isEqualByComparingTo("100");
        assertThat(row.getImporte3()).isEqualByComparingTo("150");
        assertThat(row.getImporte1original()).isEqualByComparingTo("100");
        assertThat(row.getPorcentaje()).isEqualByComparingTo("50");
    }
}

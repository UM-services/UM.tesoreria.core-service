package um.tesoreria.core.hexagonal.consultas.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaActiva;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ConsolidadoCatalogoGateway;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaActivaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsolidadoEmisionUseCaseImplTest {

    private final CuotaActivaRepository repository = mock(CuotaActivaRepository.class);
    private final ConsolidadoCatalogoGateway catalogoGateway = mock(ConsolidadoCatalogoGateway.class);

    private final ConsolidadoEmisionUseCaseImpl useCase = new ConsolidadoEmisionUseCaseImpl(
            repository, catalogoGateway);

    // protects=agrupa por facultad/lectivo/tipo/sede y separa lo cobrado dentro del plazo de lo tardío o impago;
    // fails_when=mezcla grupos, cuenta un pago tardío como cobrado o incluye una cuota sin pago.
    @Test
    void consolidaEmitidasYCobradasDentroDelPlazo() {
        when(repository.findAllByMesAndAnho(3, 2026)).thenReturn(List.of(
                cuota(14, 1, 38, 1, 1, "2026-03-01T00:00:00Z", 1000, "2026-03-10T00:00:00Z", 1000),
                cuota(14, 1, 38, 1, 2, "2026-03-01T00:00:00Z", 500, "2026-05-01T00:00:00Z", 500),
                cuota(14, 1, 38, 1, 3, "2026-03-01T00:00:00Z", 700, null, null),
                cuota(14, 1, 38, 2, 1, "2026-03-01T00:00:00Z", 300, "2026-02-25T00:00:00Z", 300)));
        when(catalogoGateway.facultadesNombres()).thenReturn(java.util.Map.of(14, "Facultad de Ingeniería"));
        when(catalogoGateway.lectivosNombres()).thenReturn(java.util.Map.of(1, "2026"));
        when(catalogoGateway.tiposChequeraNombres()).thenReturn(java.util.Map.of(38, "Grado"));
        when(catalogoGateway.geograficasNombres()).thenReturn(java.util.Map.of(
                1, "Sede Central", 2, "Sede Norte"));

        var filas = useCase.consolidar(2026, 3, 30);

        assertThat(filas).hasSize(2);

        var central = filas.get(0);
        assertThat(central.getFacultadNombre()).isEqualTo("Facultad de Ingeniería");
        assertThat(central.getLectivoNombre()).isEqualTo("2026");
        assertThat(central.getTipoChequeraNombre()).isEqualTo("Grado");
        assertThat(central.getGeograficaNombre()).isEqualTo("Sede Central");
        assertThat(central.getEmitidas()).isEqualTo(3);
        assertThat(central.getTotalEmitido()).isEqualByComparingTo("2200");
        assertThat(central.getCobradas()).isEqualTo(1);
        assertThat(central.getTotalCobrado()).isEqualByComparingTo("1000");

        var norte = filas.get(1);
        assertThat(norte.getGeograficaNombre()).isEqualTo("Sede Norte");
        assertThat(norte.getEmitidas()).isEqualTo(1);
        assertThat(norte.getCobradas()).isEqualTo(1);
        assertThat(norte.getTotalCobrado()).isEqualByComparingTo("300");
    }

    // protects=sin cuotas devuelve una lista vacía y no consulta los catálogos;
    // fails_when=rompe con lista vacía o devuelve una fila inventada.
    @Test
    void sinCuotasDevuelveListaVacia() {
        when(repository.findAllByMesAndAnho(4, 2026)).thenReturn(List.of());

        assertThat(useCase.consolidar(2026, 4, 30)).isEmpty();
    }

    private static CuotaActiva cuota(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                     Integer geograficaId, Integer numero, String vencimiento,
                                     Integer importe1, String fechaPago, Integer importePago) {
        return CuotaActiva.builder()
                .facultadId(facultadId)
                .lectivoId(lectivoId)
                .tipoChequeraId(tipoChequeraId)
                .geograficaId(geograficaId)
                .productoId(1)
                .alternativaId(1)
                .cuotaId(numero)
                .mes(3)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse(vencimiento))
                .importe1(importe1 == null ? null : BigDecimal.valueOf(importe1))
                .fechaPago(fechaPago == null ? null : OffsetDateTime.parse(fechaPago))
                .importePago(importePago == null ? null : BigDecimal.valueOf(importePago))
                .build();
    }

}

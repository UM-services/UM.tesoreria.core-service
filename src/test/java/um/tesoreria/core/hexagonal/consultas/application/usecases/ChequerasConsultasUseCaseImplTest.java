package um.tesoreria.core.hexagonal.consultas.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.consultas.domain.model.ChequeraSerieReporteConsulta;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ChequerasConsultasGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ChequerasConsultasUseCaseImplTest {

    private final ChequerasConsultasGateway gateway = mock(ChequerasConsultasGateway.class);
    private final ChequerasConsultasUseCaseImpl useCase = new ChequerasConsultasUseCaseImpl(gateway);

    @Test
    void sinSeriesDevuelveElReporteVacioConSusColumnas() {
        when(gateway.findSeriesByLectivo(14)).thenReturn(List.of());

        var reporte = useCase.curso(14);

        assertThat(reporte.getTitulo()).isEqualTo("Chequeras de Grado por Curso");
        assertThat(reporte.getColumnas()).hasSize(14);
        assertThat(reporte.getFilas()).isEmpty();
    }

    @Test
    void armaLaFilaConCatalogosYOrdenaPorCursoCarreraYPersona() {
        when(gateway.findSeriesByLectivo(14)).thenReturn(List.of(
                serie(1L, 1, 1, 1, 31432494, 1, 2, 1),
                serie(2L, 1, 2, 1, 100, 1, 1, 1)));
        when(gateway.findPersonaApellidoNombreByUnified(List.of("31432494.1", "100.1")))
                .thenReturn(Map.of("31432494.1", "HERNANDEZ, Adriano", "100.1", "ALVAREZ, Ana"));
        when(gateway.findLegajosByUnified(List.of("31432494.1", "100.1"))).thenReturn(Map.of());
        when(gateway.findFacultadNombres()).thenReturn(Map.of(1, "Facultad"));
        when(gateway.findTiposChequera()).thenReturn(Map.of());
        when(gateway.findClasesChequera()).thenReturn(Map.of());
        when(gateway.findGeograficaNombres()).thenReturn(Map.of(1, "Mendoza"));
        when(gateway.findLectivoNombres()).thenReturn(Map.of(14, "2024"));
        when(gateway.findPlanNombres()).thenReturn(Map.of());
        when(gateway.findCarreraNombres()).thenReturn(Map.of());

        var reporte = useCase.curso(14);

        assertThat(reporte.getFilas()).hasSize(2);
        assertThat(reporte.getFilas().getFirst().get(6)).isEqualTo("ALVAREZ, Ana");
        assertThat(reporte.getFilas().get(1).get(6)).isEqualTo("HERNANDEZ, Adriano");
    }

    private ChequeraSerieReporteConsulta serie(Long id, Integer fac, Integer tipo, Integer geo,
                                               Integer persona, Integer doc, Integer curso, Integer cuotas) {
        return ChequeraSerieReporteConsulta.builder()
                .chequeraId(id).facultadId(fac).tipoChequeraId(tipo).chequeraSerieId(id)
                .geograficaId(geo).personaId(new BigDecimal(persona)).documentoId(doc).lectivoId(14)
                .cursoId(curso).cuotasPagadas(cuotas).algoPagado((byte) 0).asentado((byte) 0)
                .fecha(OffsetDateTime.parse("2024-03-01T00:00:00Z")).build();
    }
}

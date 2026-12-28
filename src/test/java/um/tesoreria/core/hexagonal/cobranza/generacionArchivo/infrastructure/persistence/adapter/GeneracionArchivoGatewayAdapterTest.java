package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllInconsistenciasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.IsPagadoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePersona;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieTipoChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionInconsistenciaCuota;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.GeneracionSerie;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GeneracionArchivoGatewayAdapterTest {

    private final GetChequeraCuotaByUniqueUseCase getCuota = mock(GetChequeraCuotaByUniqueUseCase.class);
    private final UpdateChequeraCuotaUseCase updateCuota = mock(UpdateChequeraCuotaUseCase.class);
    private final FindAllInconsistenciasUseCase findInconsistencias = mock(FindAllInconsistenciasUseCase.class);
    private final GetChequeraSerieByUniqueUseCase getSerie = mock(GetChequeraSerieByUniqueUseCase.class);
    private final IsPagadoUseCase isPagado = mock(IsPagadoUseCase.class);

    private final GeneracionArchivoGatewayAdapter adapter = new GeneracionArchivoGatewayAdapter(
            getCuota, updateCuota, findInconsistencias, getSerie, isPagado);

    @Test
    void mapeaCuotaSerieEInconsistenciasAlModeloLocal() {
        when(getCuota.getChequeraCuotaByUnique(2, 359, 2550L, 3, 1, 10)).thenReturn(Optional.of(
                ChequeraCuota.builder().chequeraCuotaId(77L).chequeraId(55L).facultadId(2).tipoChequeraId(359)
                        .chequeraSerieId(2550L).productoId(3).alternativaId(1).cuotaId(10).mes(12).anho(2026)
                        .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .importe1(new BigDecimal("100.00")).codigoBarras("CB")
                        .facultad(ChequeraCuotaFacultad.builder().facultadId(2).nombre("Ingeniería").build())
                        .tipoChequera(ChequeraCuotaTipoChequera.builder().tipoChequeraId(359).nombre("Alumno")
                                .claseChequeraId(2).build())
                        .producto(ChequeraCuotaProducto.builder().productoId(3).nombre("Arancel").build())
                        .chequeraSerie(um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model
                                .ChequeraCuotaChequeraSerie.builder().chequeraId(55L).personaId(new BigDecimal("42"))
                                .documentoId(1).build())
                        .build()));
        when(findInconsistencias.findAllInconsistenciasResumen(OffsetDateTime.parse("2026-12-01T00:00:00Z"),
                OffsetDateTime.parse("2026-12-31T23:59:59Z"))).thenReturn(List.of(
                new ChequeraCuotaInconsistencia(77L, 55L, 2, 359, 2550L, 3, 1, 10, 12, 2026,
                        OffsetDateTime.parse("2026-12-10T00:00:00Z"), null, null,
                        new BigDecimal("100.00"), null, null, new BigDecimal("90.00"), null, null, "CB")));
        when(getSerie.getByUnique(2, 359, 2550L)).thenReturn(Optional.of(
                ChequeraSerie.builder().chequeraId(55L).facultadId(2).tipoChequeraId(359).chequeraSerieId(2550L)
                        .personaId(new BigDecimal("42")).documentoId(1).lectivoId(37)
                        .facultad(ChequeraSerieFacultad.builder().facultadId(2).nombre("Ingeniería").build())
                        .tipoChequera(ChequeraSerieTipoChequera.builder().tipoChequeraId(359).nombre("Alumno")
                                .claseChequeraId(2).build())
                        .persona(ChequeraSeriePersona.builder().personaId(new BigDecimal("42")).documentoId(1)
                                .apellido("Pérez").nombre("Juan").build())
                        .build()));

        GeneracionCuota cuota = adapter.findCuotaByUnique(2, 359, 2550L, 3, 1, 10).orElseThrow();
        assertThat(cuota.getChequeraCuotaId()).isEqualTo(77L);
        assertThat(cuota.getFacultad().getNombre()).isEqualTo("Ingeniería");
        assertThat(cuota.getTipoChequera().getClaseChequeraId()).isEqualTo(2);
        assertThat(cuota.getProducto().getNombre()).isEqualTo("Arancel");
        assertThat(cuota.getChequeraSerie().getPersonaId()).isEqualByComparingTo("42");

        GeneracionInconsistenciaCuota inconsistencia = adapter.findInconsistenciasResumen(
                OffsetDateTime.parse("2026-12-01T00:00:00Z"),
                OffsetDateTime.parse("2026-12-31T23:59:59Z")).getFirst();
        assertThat(inconsistencia.chequeraCuotaId()).isEqualTo(77L);
        assertThat(inconsistencia.importe1Original()).isEqualByComparingTo("90.00");
        assertThat(inconsistencia.codigoBarras()).isEqualTo("CB");

        GeneracionSerie serie = adapter.findSerieByUnique(2, 359, 2550L).orElseThrow();
        assertThat(serie.getFacultad().getNombre()).isEqualTo("Ingeniería");
        assertThat(serie.getTipoChequera().getNombre()).isEqualTo("Alumno");
        assertThat(serie.getPersona().getApellido()).isEqualTo("Pérez");
    }

    @Test
    void delegaLaActualizacionDeVencimientosYElEstadoDePago() {
        OffsetDateTime venc1 = OffsetDateTime.parse("2026-12-10T00:00:00Z");
        OffsetDateTime venc2 = OffsetDateTime.parse("2026-12-20T00:00:00Z");
        OffsetDateTime venc3 = OffsetDateTime.parse("2026-12-30T00:00:00Z");
        when(isPagado.isPagado(2, 359, 2550L, 3, 1, 10)).thenReturn(true);

        adapter.actualizarVencimientosCuota(77L, venc1, venc2, venc3);

        verify(updateCuota).updateVencimientos(77L, venc1, venc2, venc3);
        assertThat(adapter.isPagado(2, 359, 2550L, 3, 1, 10)).isTrue();
    }

}

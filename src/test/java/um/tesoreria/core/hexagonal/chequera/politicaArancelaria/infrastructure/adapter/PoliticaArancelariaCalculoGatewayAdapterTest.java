package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.exception.ArancelPorcentajeException;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.ports.in.FindByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.CuotaReferenciaUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.model.LectivoCuota;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.FindLectivoCuotaByFechaUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.FindLectivoCuotaByUniqueKeyUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaReferencia;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaSeleccion;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLastLectivoUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaCalculoGatewayAdapterTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 23);
    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-12-23T00:00:00Z");

    private final FindByUniqueUseCase findArancelPorcentaje = mock(FindByUniqueUseCase.class);
    private final CuotaReferenciaUseCase cuotaReferenciaUseCase = mock(CuotaReferenciaUseCase.class);
    private final FindLectivoCuotaByFechaUseCase findLectivoCuotaByFecha = mock(FindLectivoCuotaByFechaUseCase.class);
    private final FindLectivoCuotaByUniqueKeyUseCase findLectivoCuotaByUniqueKey =
            mock(FindLectivoCuotaByUniqueKeyUseCase.class);
    private final GetLectivoByFechaUseCase getLectivoByFecha = mock(GetLectivoByFechaUseCase.class);
    private final GetLastLectivoUseCase getLastLectivo = mock(GetLastLectivoUseCase.class);
    private final PoliticaArancelariaCalculoGatewayAdapter adapter = new PoliticaArancelariaCalculoGatewayAdapter(
            findArancelPorcentaje, cuotaReferenciaUseCase, findLectivoCuotaByFecha, findLectivoCuotaByUniqueKey,
            getLectivoByFecha, getLastLectivo);

    @Test
    void resuelvePorcentajeYDevuelveVacioSiNoExiste() {
        when(findArancelPorcentaje.findByUnique(46, 3))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(new BigDecimal("50")).build());
        when(findArancelPorcentaje.findByUnique(99, 3))
                .thenThrow(new ArancelPorcentajeException(99, 3));
        when(findArancelPorcentaje.findByUnique(46, 2))
                .thenReturn(ArancelPorcentaje.builder().porcentaje(null).build());

        assertThat(adapter.findPorcentaje(46, 3)).contains(new BigDecimal("50"));
        assertThat(adapter.findPorcentaje(99, 3)).isEmpty();
        assertThat(adapter.findPorcentaje(46, 2)).contains(new BigDecimal("100"));
        assertThat(adapter.findPorcentaje(null, 3)).isEmpty();
    }

    @Test
    void mapeaLaReferenciaYDelegaInvalidacion() {
        var seleccion = new PoliticaArancelariaSeleccion(new BigDecimal("111"), 1, 14, 38, 1, 5L,
                2, 3, 46, 46, BigDecimal.ZERO);
        when(cuotaReferenciaUseCase.resolver(any(), any(), any())).thenReturn(
                new CuotaReferenciaUseCase.Referencia(9L, "key", "MISMO_PRODUCTO", "MISMA_SERIE",
                        new BigDecimal("150")));

        PoliticaArancelariaReferencia referencia = adapter.resolver(seleccion, HOY, 37);

        assertThat(referencia.chequeraCuotaId()).isEqualTo(9L);
        assertThat(referencia.key()).isEqualTo("key");
        assertThat(referencia.regla()).isEqualTo("MISMO_PRODUCTO");
        assertThat(referencia.valor()).isEqualByComparingTo("150");
        adapter.invalidarReferencias();
        verify(cuotaReferenciaUseCase).invalidar();
    }

    @Test
    void mapeaDisenoYResuelveLectivos() {
        when(findLectivoCuotaByFecha.findCuotaByFecha(14, 37, 38, 2, 1, FECHA))
                .thenReturn(Optional.of(LectivoCuota.builder().facultadId(14).lectivoId(37)
                        .tipoChequeraId(38).productoId(2).alternativaId(1).cuotaId(3).mes(4).anho(2026)
                        .vencimiento1(FECHA).importe1(new BigDecimal("100")).importe2(new BigDecimal("110"))
                        .importe3(new BigDecimal("120")).tramoId(1).build()));
        when(findLectivoCuotaByUniqueKey.findByUniqueKey(14, 37, 38, 2, 1, 3)).thenReturn(Optional.empty());
        when(getLectivoByFecha.getLectivoByFecha(FECHA)).thenReturn(Optional.of(Lectivo.builder().lectivoId(37).build()));
        when(getLastLectivo.getLastLectivo()).thenReturn(Optional.of(Lectivo.builder().lectivoId(37).build()));

        var diseno = adapter.findLectivoCuotaPorFecha(14, 37, 38, 2, 1, FECHA).orElseThrow();
        assertThat(diseno.getFacultadId()).isEqualTo(14);
        assertThat(diseno.getImporte1()).isEqualByComparingTo("100");
        assertThat(adapter.findLectivoCuotaByUniqueKey(14, 37, 38, 2, 1, 3)).isEmpty();
        assertThat(adapter.findLectivoIdByFecha(FECHA)).isEqualTo(37);
        assertThat(adapter.findLastLectivoId()).contains(37);
    }

    @Test
    void fallaSiNoHayLectivoParaLaFecha() {
        when(getLectivoByFecha.getLectivoByFecha(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter.findLectivoIdByFecha(FECHA))
                .isInstanceOf(IllegalStateException.class);
    }
}

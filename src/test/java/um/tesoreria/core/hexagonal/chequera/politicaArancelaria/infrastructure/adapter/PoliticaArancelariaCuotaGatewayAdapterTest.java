package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalcularCodigoBarrasCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaEscalarUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetCuotaActualUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GuardarChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaCuotaGatewayAdapterTest {

    private final GetChequeraCuotaByUniqueUseCase getByUnique = mock(GetChequeraCuotaByUniqueUseCase.class);
    private final GetChequeraCuotaEscalarUseCase getEscalar = mock(GetChequeraCuotaEscalarUseCase.class);
    private final GetCuotaActualUseCase getCuotaActual = mock(GetCuotaActualUseCase.class);
    private final FindChequeraCuotasPoliticaUseCase findPolitica = mock(FindChequeraCuotasPoliticaUseCase.class);
    private final GuardarChequeraCuotasPoliticaUseCase guardarPolitica =
            mock(GuardarChequeraCuotasPoliticaUseCase.class);
    private final CalcularCodigoBarrasCuotaUseCase calcularBarras = mock(CalcularCodigoBarrasCuotaUseCase.class);
    private final PoliticaArancelariaCuotaGatewayAdapter adapter = new PoliticaArancelariaCuotaGatewayAdapter(
            getByUnique, getEscalar, getCuotaActual, findPolitica, guardarPolitica, calcularBarras);

    @Test
    void mapeaCuotasEscalares() {
        var cuota = ChequeraCuota.builder().chequeraCuotaId(9L).chequeraId(8L).facultadId(14)
                .tipoChequeraId(38).chequeraSerieId(5L).productoId(2).alternativaId(1).cuotaId(3)
                .mes(4).anho(2026).pagado((byte) 1).importe1(BigDecimal.TEN).build();
        when(getByUnique.getChequeraCuotaByUnique(14, 38, 5L, 2, 1, 3)).thenReturn(Optional.of(cuota));
        when(getEscalar.getById(9L)).thenReturn(Optional.of(cuota));
        when(findPolitica.findAllPoliticaBySeries(14, 38, List.of(5L), 1)).thenReturn(List.of(cuota));

        assertThat(adapter.findByUnique(14, 38, 5L, 2, 1, 3).orElseThrow().getChequeraCuotaId()).isEqualTo(9L);
        assertThat(adapter.findById(9L).orElseThrow().getChequeraId()).isEqualTo(8L);
        assertThat(adapter.findAllPoliticaBySeries(14, 38, List.of(5L), 1)).singleElement()
                .extracting(PoliticaArancelariaCuota::getPagado).isEqualTo((byte) 1);
    }

    @Test
    void calculaCodigoDeBarrasYAplicaVencimientos() {
        var cuota = PoliticaArancelariaCuota.builder().chequeraCuotaId(1L).facultadId(14).tipoChequeraId(38)
                .chequeraSerieId(5L).productoId(2).mes(4).anho(2026).cuotaId(3)
                .importe1(BigDecimal.TEN).importe2(BigDecimal.valueOf(11)).importe3(BigDecimal.valueOf(12))
                .vencimiento1(OffsetDateTime.parse("2026-04-01T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-04-10T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2026-04-20T00:00:00Z")).build();
        when(calcularBarras.calcular(any())).thenReturn(new CalcularCodigoBarrasCuotaUseCase.Resultado(
                "CODIGO",
                OffsetDateTime.parse("2026-04-02T00:00:00Z"),
                cuota.getVencimiento2(), cuota.getVencimiento3()));

        assertThat(adapter.calcularCodigoBarras(cuota)).isEqualTo("CODIGO");
        assertThat(cuota.getVencimiento1()).isEqualTo(OffsetDateTime.parse("2026-04-02T00:00:00Z"));
    }

    @Test
    void guardaEnLoteConTodosLosCamposEscalares() {
        var cuota = PoliticaArancelariaCuota.builder().chequeraCuotaId(1L).facultadId(14).tipoChequeraId(38)
                .chequeraSerieId(5L).productoId(2).alternativaId(1).cuotaId(3).manual((byte) 1)
                .importe1(BigDecimal.TEN).codigoBarras("C").i2Of5("I").build();

        adapter.saveAll(List.of(cuota));

        ArgumentCaptor<List<GuardarChequeraCuotasPoliticaUseCase.Cuota>> captor = ArgumentCaptor.forClass(List.class);
        verify(guardarPolitica).saveAll(captor.capture());
        assertThat(captor.getValue()).singleElement().satisfies(guardada -> {
            assertThat(guardada.chequeraCuotaId()).isEqualTo(1L);
            assertThat(guardada.facultadId()).isEqualTo(14);
            assertThat(guardada.manual()).isEqualTo((byte) 1);
            assertThat(guardada.codigoBarras()).isEqualTo("C");
        });
    }
}

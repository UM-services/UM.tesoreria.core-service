package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UpdateBarrasUseCaseImplTest {

    private final UpdateBarrasUseCaseImpl useCase = new UpdateBarrasUseCaseImpl(null, null);

    private ChequeraCuota.ChequeraCuotaBuilder cuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer productoId, Integer cuotaId,
                                                     String importe1, String importe2, String importe3) {
        return ChequeraCuota.builder()
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .productoId(productoId)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .mes(12)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .importe1(new BigDecimal(importe1))
                .importe2(new BigDecimal(importe2))
                .importe3(new BigDecimal(importe3));
    }

    @Test
    void redondeaCadaImporteAntesDeRestarComoElLegacy() {
        // 2-359-2550: dif3 real 9517,50 -> el legacy da 09517 (CLng de cada importe), no 09518.
        var cheque = cuota(2, 359, 2550L, 3, 10,
                "317250.0000", "326767.5000", "336285.0000").build();

        assertThat(useCase.calculateCodigoBarras(cheque))
                .isEqualTo("2550235902550312261003172501012202609518021095170315");
    }

    @Test
    void redondeaAlParMasCercanoEnElSegundoImporte() {
        // 2-519-367: 343762,50 -> CLng = 343762 (par), dif2 = 10012.
        var cheque = cuota(2, 519, 367L, 3, 10,
                "333750.0000", "343762.5000", "353775.0000").build();

        assertThat(useCase.calculateCodigoBarras(cheque))
                .isEqualTo("2550251900367312261003337501012202610012021100130314");
    }

    @Test
    void armaElCodigoCompletoCuandoLaCuotaTieneImportes() {
        // 2-592-40-1-9-6: el código guardado estaba en cero; con importes debe salir completo.
        var cheque = cuota(2, 592, 40L, 9, 6,
                "70000.0000", "77000.0000", "80500.0000").build();

        assertThat(useCase.calculateCodigoBarras(cheque))
                .isEqualTo("2550259200040912260600700001012202607000021035000310");
    }

    @Test
    void actualizaCodigoBarrasEI2of5SoloDeLasCuotasActivas() {
        var find = mock(FindAllCuotasByChequeraUseCase.class);
        var save = mock(SaveAllChequeraCuotasUseCase.class);
        var impl = new UpdateBarrasUseCaseImpl(find, save);
        var activa = cuota(2, 359, 2550L, 3, 10,
                "317250.0000", "326767.5000", "336285.0000")
                .pagado((byte) 0).baja((byte) 0).build();
        var pagada = cuota(2, 359, 2550L, 3, 11,
                "317250.0000", "326767.5000", "336285.0000")
                .pagado((byte) 1).baja((byte) 0).build();
        when(find.findAllByChequera(2, 359, 2550L)).thenReturn(List.of(activa, pagada));
        when(save.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var actualizadas = impl.updateBarras(2, 359, 2550L);

        assertThat(actualizadas).hasSize(1);
        assertThat(actualizadas.get(0).getCodigoBarras())
                .isEqualTo("2550235902550312261003172501012202609518021095170315");
        assertThat(actualizadas.get(0).getI2Of5()).isNotBlank();
        verify(save).saveAll(any());
    }

}

package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BorradorChequeraTest {

    @Test
    void totalBorradorSumaSoloLaAlternativaElegida() {
        BorradorChequera borrador = BorradorChequera.builder()
                .alternativaId(2)
                .cuotas(List.of(
                        cuota(1, BigDecimal.ZERO),
                        cuota(2, new BigDecimal("150000.00"))))
                .build();

        assertThat(borrador.totalBorrador()).isEqualByComparingTo("150000");
        assertThat(borrador.totalBorrador(1)).isEqualByComparingTo("0");
    }

    private static BorradorCuota cuota(int alternativaId, BigDecimal importe) {
        return BorradorCuota.builder()
                .productoId(1)
                .alternativaId(alternativaId)
                .cuotaId(1)
                .importe1Borrador(importe)
                .build();
    }
}

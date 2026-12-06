package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BorradorCuotaTest {

    @Test
    void unaCuotaNormalAdmitePoliticaSinConfirmacion() {
        BorradorCuota cuota = cuota((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0);

        assertTrue(cuota.politicaAplicable());
        assertFalse(cuota.requiereConfirmacionPolitica());
    }

    @Test
    void unaCuotaManualAdmitePoliticaYRequiereConfirmacion() {
        BorradorCuota cuota = cuota((byte) 0, (byte) 0, (byte) 1, (byte) 0, (byte) 1);

        assertTrue(cuota.politicaAplicable());
        assertTrue(cuota.requiereConfirmacionPolitica());
    }

    @Test
    void unaCuotaBloqueadaAdmitePoliticaYRequiereConfirmacion() {
        BorradorCuota cuota = cuota((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 1);

        assertTrue(cuota.politicaAplicable());
        assertTrue(cuota.requiereConfirmacionPolitica());
    }

    @Test
    void unaCuotaPagadaNoAdmitePolitica() {
        BorradorCuota cuota = cuota((byte) 1, (byte) 0, (byte) 0, (byte) 0, (byte) 1);

        assertFalse(cuota.politicaAplicable());
        assertFalse(cuota.requiereConfirmacionPolitica());
    }

    @Test
    void unaCuotaDeBajaNoAdmitePolitica() {
        BorradorCuota cuota = cuota((byte) 0, (byte) 1, (byte) 0, (byte) 0, (byte) 1);

        assertFalse(cuota.politicaAplicable());
        assertFalse(cuota.requiereConfirmacionPolitica());
    }

    @Test
    void unaCuotaCompensadaNoAdmitePolitica() {
        BorradorCuota cuota = cuota((byte) 0, (byte) 0, (byte) 0, (byte) 1, (byte) 1);

        assertFalse(cuota.politicaAplicable());
        assertFalse(cuota.requiereConfirmacionPolitica());
    }

    private BorradorCuota cuota(byte pagado, byte baja, byte manual, byte compensada, byte bloqueado) {
        return BorradorCuota.builder()
                .productoId(2)
                .alternativaId(1)
                .cuotaId(1)
                .pagado(pagado)
                .baja(baja)
                .manual(manual)
                .compensada(compensada)
                .bloqueado(bloqueado)
                .build();
    }
}

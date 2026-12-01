package um.tesoreria.core.util;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SantanderContratosLayoutTest {

    private static final String CBU = "0720000123456789012345";

    @Test
    void laCabeceraTieneElProductoDeContratados() {
        String header = SantanderContratosLayout.header(3);

        assertThat(header).hasSize(650);
        assertThat(header).startsWith("H" + "30518594466" + "0" + "013" + "01" + "007" + "00003" + "00000");
    }

    @Test
    void elDetalleRespetaLongitudCuitCbuEImporteEnCentavos() {
        String detalle = SantanderContratosLayout.detalle(123L, 2026, 12, "PEREZ, JUAN", "20123456786", CBU,
                LocalDate.of(2026, 12, 15), new BigDecimal("1234.56"));

        assertThat(detalle).hasSize(650);
        assertThat(detalle).startsWith("D" + " " + "0" + "000000000000123" + "RC" + "000000000202612" + "0000");
        assertThat(detalle).contains("PEREZ, JUAN" + " ".repeat(19));
        assertThat(detalle).contains("20123456786");
        assertThat(detalle).contains("20261215");
        // 1234,56 -> 123456 centavos en 15 posiciones
        assertThat(detalle).contains("000000000123456" + "50");
        assertThat(detalle).contains("0" + CBU.substring(0, 8) + "000" + CBU.substring(8));
    }

    @Test
    void elTrailerLlevaElTotalEnCentavosYLaCantidad() {
        String trailer = SantanderContratosLayout.trailer(new BigDecimal("3000.00"), 2);

        assertThat(trailer).hasSize(650);
        assertThat(trailer).startsWith("T" + "000000000000000" + "000000000300000" + "0000002");
    }

    @Test
    void serializaConCrlfYAnsi() {
        byte[] contenido = SantanderContratosLayout.serializar(
                List.of(SantanderContratosLayout.header(1), SantanderContratosLayout.trailer(BigDecimal.ZERO, 0)));

        String texto = new String(contenido, SantanderContratosLayout.CHARSET_ANSI);
        assertThat(texto.split("\r\n")).hasSize(2);
        assertThat(texto).endsWith("\r\n");
        // ANSI: sin BOM y con un byte por carácter ASCII
        assertThat(contenido).hasSize((650 + 2) * 2);
        assertThat(new String(contenido, StandardCharsets.US_ASCII)).hasSize((650 + 2) * 2);
    }

    @Test
    void rechazaUnCbuQueNoTiene22Digitos() {
        assertThatThrownBy(() -> SantanderContratosLayout.detalle(1L, 2026, 12, "X", "20123456786", "072",
                LocalDate.of(2026, 12, 15), BigDecimal.TEN))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

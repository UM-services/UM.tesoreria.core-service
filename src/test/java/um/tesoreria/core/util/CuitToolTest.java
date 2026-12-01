package um.tesoreria.core.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CuitToolTest {

    @Test
    void normalizaQuitandoGuionesYPuntos() {
        assertThat(CuitTool.normalizar("20-12345678-6")).isEqualTo("20123456786");
        assertThat(CuitTool.normalizar("20.123.456.786")).isEqualTo("20123456786");
        assertThat(CuitTool.normalizar(null)).isEmpty();
    }

    @Test
    void validaElDigitoVerificador() {
        assertThat(CuitTool.valido("20123456786")).isTrue();
        assertThat(CuitTool.valido("20-12345678-6")).isTrue();
        assertThat(CuitTool.valido("30518594466")).isTrue();
        assertThat(CuitTool.valido("20123456787")).isFalse();
        assertThat(CuitTool.valido("123")).isFalse();
    }

    @Test
    void generaElCuitConElPrefijoDelSexo() {
        assertThat(CuitTool.generar("12345678", "M")).isEqualTo("20123456786");
        assertThat(CuitTool.generar("12345678", "F")).isEqualTo("27123456780");
        assertThat(CuitTool.generar("12345678", null)).isEqualTo("30123456781");
    }

    @Test
    void paraArchivoRespetaElCuitExistenteYGeneraSiEsInvalido() {
        assertThat(CuitTool.paraArchivo("20-12345678-6", "12345678", "M")).isEqualTo("20123456786");
        assertThat(CuitTool.paraArchivo("", "12345678", "M")).isEqualTo("20123456786");
        assertThat(CuitTool.paraArchivo(null, "12345678", "F")).isEqualTo("27123456780");
    }
}

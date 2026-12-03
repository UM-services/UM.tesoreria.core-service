package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.web;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

class AsientoIngresoExceptionAdviceTest {

    private final AsientoIngresoExceptionAdvice advice = new AsientoIngresoExceptionAdvice();

    @Test
    void duplicadoEnChequeraPagoAsientoSeInformaComoRegeneracionFallida() {
        var respuesta = advice.integridad(new DataIntegrityViolationException(
                "could not execute statement [Duplicate entry '2-524-66-3-1-9-0-1' for key 'CPA_Fac_ID'] "
                        + "[insert into chequera_pago_asiento ...]"));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().codigo()).isEqualTo("REGENERACION_FALLIDA");
        assertThat(respuesta.getBody().message()).contains("chequera_pago_asiento");
    }

    @Test
    void otroErrorDeIntegridadSigueSiendoConcurrencia() {
        var respuesta = advice.integridad(new DataIntegrityViolationException(
                "Duplicate entry 'x' for key 'ina_fecha'"));

        assertThat(respuesta.getBody()).isNotNull();
        assertThat(respuesta.getBody().codigo()).isEqualTo("CONCURRENCIA");
    }

}

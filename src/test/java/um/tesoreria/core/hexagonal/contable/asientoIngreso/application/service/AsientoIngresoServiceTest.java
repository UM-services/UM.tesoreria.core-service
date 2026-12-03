package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.application.exception.AsientoIngresoException;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAccion;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoResultado;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.CancelarJobAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.ConsultarAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.ConsultarJobAsientoIngresoUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.IniciarRegeneracionMasivaUseCase;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.in.RegenerarAsientoIngresoUseCase;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoIngresoServiceTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 11, 10, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    ConsultarAsientoIngresoUseCase consultarUseCase;
    @Mock
    RegenerarAsientoIngresoUseCase regenerarUseCase;
    @Mock
    IniciarRegeneracionMasivaUseCase iniciarMasivaUseCase;
    @Mock
    ConsultarJobAsientoIngresoUseCase consultarJobUseCase;
    @Mock
    CancelarJobAsientoIngresoUseCase cancelarJobUseCase;

    AsientoIngresoService service;

    @BeforeEach
    void preparar() {
        service = new AsientoIngresoService(consultarUseCase, regenerarUseCase, iniciarMasivaUseCase,
                consultarJobUseCase, cancelarJobUseCase);
    }

    @Test
    void duplicadoEnChequeraPagoAsientoNoSeReintentaYSeInformaComoRegeneracionFallida() {
        when(regenerarUseCase.regenerar(FECHA, 18)).thenThrow(new DataIntegrityViolationException(
                "could not execute statement [Duplicate entry '2-524-66-3-1-9-0-1' for key 'CPA_Fac_ID'] "
                        + "[insert into chequera_pago_asiento ...]"));

        assertThatThrownBy(() -> service.regenerar(FECHA, 18))
                .isInstanceOfSatisfying(AsientoIngresoException.class, ex -> {
                    assertThat(ex.getCodigo()).isEqualTo(
                            AsientoIngresoException.Codigo.REGENERACION_FALLIDA);
                    assertThat(ex.getMessage()).contains("chequera_pago_asiento");
                });

        verify(regenerarUseCase, times(1)).regenerar(FECHA, 18);
    }

    @Test
    void duplicadoDeIngresoAsientoSeReintentaUnaVez() {
        AsientoIngresoResultado resultado = AsientoIngresoResultado.builder()
                .accion(AsientoIngresoAccion.GENERADO)
                .build();
        when(regenerarUseCase.regenerar(FECHA, 3))
                .thenThrow(new DataIntegrityViolationException("Duplicate entry 'x' for key 'ina_fecha'"))
                .thenReturn(resultado);

        assertThat(service.regenerar(FECHA, 3)).isSameAs(resultado);

        verify(regenerarUseCase, times(2)).regenerar(FECHA, 3);
    }

    @Test
    void bloqueoPesimistaSeReintentaUnaVez() {
        AsientoIngresoResultado resultado = AsientoIngresoResultado.builder()
                .accion(AsientoIngresoAccion.GENERADO)
                .build();
        when(regenerarUseCase.regenerar(FECHA, 3))
                .thenThrow(new PessimisticLockingFailureException("lock"))
                .thenReturn(resultado);

        assertThat(service.regenerar(FECHA, 3)).isSameAs(resultado);

        verify(regenerarUseCase, times(2)).regenerar(FECHA, 3);
    }

}

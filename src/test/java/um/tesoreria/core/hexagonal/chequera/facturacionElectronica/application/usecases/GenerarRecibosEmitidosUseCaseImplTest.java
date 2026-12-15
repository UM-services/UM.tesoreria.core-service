package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.RecibosEmitidosReportPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GenerarRecibosEmitidosUseCaseImplTest {

    private static final Long USER_ID = 5L;
    private static final LocalDate DESDE = LocalDate.of(2026, 12, 1);
    private static final LocalDate HASTA = LocalDate.of(2026, 12, 15);

    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);
    private final RecibosEmitidosReportPort reportPort = mock(RecibosEmitidosReportPort.class);

    private final GenerarRecibosEmitidosUseCaseImpl useCase =
            new GenerarRecibosEmitidosUseCaseImpl(sedeAccessPort, reportPort);

    @Test
    void validaAlcanceGlobalYGeneraLaPlanilla() {
        byte[] bytes = new byte[]{1, 2, 3};
        when(reportPort.generar(DESDE, HASTA)).thenReturn(bytes);

        byte[] result = useCase.generar(USER_ID, DESDE, HASTA);

        assertThat(result).isEqualTo(bytes);
        verify(sedeAccessPort).validarAlcanceGlobal(USER_ID);
    }

    @Test
    void rechazaFechasNulas() {
        assertThatThrownBy(() -> useCase.generar(USER_ID, null, HASTA))
                .isInstanceOf(FacturacionElectronicaChequeraException.class)
                .hasMessageContaining("fechaDesde y fechaHasta");
        verifyNoInteractions(reportPort);
    }
}

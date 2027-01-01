package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPagoDesincronizado;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoSincronizacionQueryPort;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SincronizarFechaPagoProveedorUseCaseImplTest {

    @Mock
    ProveedorPagoSincronizacionQueryPort queryPort;
    @Mock
    ProveedorPagoRepository repository;

    @Test
    void actualizaSoloLosPagosConFechaDesincronizada() {
        OffsetDateTime emitida = OffsetDateTime.parse("2026-05-10T00:00:00Z");
        OffsetDateTime actual = OffsetDateTime.parse("2026-05-11T00:00:00Z");
        when(queryPort.findDesincronizados()).thenReturn(List.of(
                new ProveedorPagoDesincronizado(1L, emitida),
                new ProveedorPagoDesincronizado(2L, emitida)));
        when(repository.findAllByIdIn(anyList())).thenReturn(List.of(
                new ProveedorPago(1L, 10L, 20L, BigDecimal.TEN, actual, null, null, null),
                new ProveedorPago(2L, 11L, 21L, BigDecimal.ONE, emitida, null, null, null)));

        int actualizados = new SincronizarFechaPagoProveedorUseCaseImpl(queryPort, repository)
                .sincronizarFechaPago();

        assertThat(actualizados).isEqualTo(1);
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                pago -> pago.proveedorPagoId().equals(1L) && pago.fechaPago().equals(emitida)));
        verify(repository, never()).save(org.mockito.ArgumentMatchers.argThat(
                pago -> pago.proveedorPagoId().equals(2L)));
    }

    @Test
    void sinDesincronizadosNoConsultaPagos() {
        when(queryPort.findDesincronizados()).thenReturn(List.of());

        assertThat(new SincronizarFechaPagoProveedorUseCaseImpl(queryPort, repository)
                .sincronizarFechaPago()).isZero();
        verify(repository, never()).findAllByIdIn(anyList());
    }
}

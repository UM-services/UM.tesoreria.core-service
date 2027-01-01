package um.tesoreria.core.hexagonal.compras.compra.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.AsientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorMovimientoData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraServiceAnulateValorEjercicioTest {

    @Mock
    CompraGateway gateway;

    final OffsetDateTime fechaContable = OffsetDateTime.parse("2026-06-30T00:00:00Z");
    final OffsetDateTime anulacion = OffsetDateTime.parse("2026-10-21T00:00:00Z");

    void preparar(int bloqueado) {
        ValorMovimientoData valor = new ValorMovimientoData(5L, null, null, 0L, null, null,
                BigDecimal.ZERO, "Emitido", "", "", 0L, fechaContable, 3, "", null, null);
        when(gateway.findValorMovimiento(5L)).thenReturn(Optional.of(valor));
        when(gateway.ejercicioBloqueado(fechaContable)).thenReturn(bloqueado);
        when(gateway.findBancoMovimientoByValorMovimiento(5L)).thenReturn(Optional.empty());
        if (bloqueado == 1) {
            when(gateway.contraAsiento(eq(fechaContable), eq(3), eq(anulacion)))
                    .thenReturn(new AsientoData(anulacion, 9));
        }
        CompraService compra = new CompraService(gateway);

        compra.anulateValor(5L, anulacion);

        if (bloqueado == 0) {
            verify(gateway).deleteAsiento(fechaContable, 3);
            verify(gateway, never()).contraAsiento(any(), any(), any());
        } else {
            verify(gateway).contraAsiento(fechaContable, 3, anulacion);
            verify(gateway, never()).deleteAsiento(any(), any());
        }
        verify(gateway).updateValorMovimiento(eq(5L), any());
    }

    @Test
    void ejercicioAbiertoEliminaElAsientoOriginal() {
        preparar(0);
    }

    @Test
    void ejercicioBloqueadoGeneraContraAsientoYConservaElOriginal() {
        preparar(1);
    }
}

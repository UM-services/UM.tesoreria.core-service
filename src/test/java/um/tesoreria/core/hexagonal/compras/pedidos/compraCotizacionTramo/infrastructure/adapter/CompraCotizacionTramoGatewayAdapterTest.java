package um.tesoreria.core.hexagonal.compras.pedidos.compraCotizacionTramo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.model.CompraReferencia;
import um.tesoreria.core.hexagonal.compras.pedidos.compraReferencia.domain.ports.in.GetReferenciaByEjercicioUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompraCotizacionTramoGatewayAdapterTest {

    @Mock GetReferenciaByEjercicioUseCase getReferenciaByEjercicioUseCase;
    @InjectMocks CompraCotizacionTramoGatewayAdapter adapter;

    @Test
    void mapeaLaReferenciaDelEjercicio() {
        when(getReferenciaByEjercicioUseCase.getByEjercicioId(15)).thenReturn(Optional.of(CompraReferencia.builder()
                .ejercicioId(15).importe(new BigDecimal("100000")).build()));

        var referencia = adapter.findReferencia(15).orElseThrow();

        assertThat(referencia.ejercicioId()).isEqualTo(15);
        assertThat(referencia.importe()).isEqualByComparingTo("100000");
    }
}

package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaPago;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.out.TipoPagoFechaRepository;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TipoPagoFechaServiceTest {

    @Mock
    TipoPagoFechaRepository repository;

    @Test
    void combinaAcreditacionesSinMercadoPagoYPagosDeMercadoPago() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-12-20T00:00:00Z");
        when(repository.findAcreditacionesByFecha(fecha)).thenReturn(List.of(
                TipoPagoFechaAcreditacion.builder().uniqueId("a1").tipoPagoId(1)
                        .fechaAcreditacion(fecha).build(),
                TipoPagoFechaAcreditacion.builder().uniqueId("a18").tipoPagoId(18)
                        .fechaAcreditacion(fecha).build()));
        when(repository.findPagosByFecha(fecha)).thenReturn(List.of(
                TipoPagoFechaPago.builder().uniqueId("p18").tipoPagoId(18).fechaPago(fecha).build(),
                TipoPagoFechaPago.builder().uniqueId("p2").tipoPagoId(2).fechaPago(fecha).build()));

        var result = new TipoPagoFechaService(repository).findAllByFecha(fecha);

        assertThat(result).extracting(item -> item.getUniqueId()).containsExactly("a1", "p18");
        assertThat(result).allMatch(item -> item.getFecha().equals(fecha));
    }
}

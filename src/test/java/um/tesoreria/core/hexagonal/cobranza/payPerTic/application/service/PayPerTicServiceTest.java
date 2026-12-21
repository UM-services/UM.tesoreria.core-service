package um.tesoreria.core.hexagonal.cobranza.payPerTic.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.application.exception.PayPerTicException;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.PayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.PayPerTicRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayPerTicServiceTest {

    private PayPerTicRepository repository;
    private PayPerTicService service;
    private final OffsetDateTime desde = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private final OffsetDateTime hasta = OffsetDateTime.of(2026, 4, 30, 0, 0, 0, 0, ZoneOffset.UTC);

    @BeforeEach
    void setUp() {
        repository = mock(PayPerTicRepository.class);
        service = new PayPerTicService(repository);
    }

    @Test
    void buscaPorPeriodoYPorId() {
        PayPerTic pago = PayPerTic.builder().payperticId("id-1").build();
        when(repository.findAllByPaymentdateBetween(desde, hasta)).thenReturn(List.of(pago));
        when(repository.findByPayperticId("id-1")).thenReturn(Optional.of(pago));

        assertThat(service.findAllByPeriodo(desde, hasta)).containsExactly(pago);
        assertThat(service.findByPayperticId("id-1")).isSameAs(pago);
    }

    @Test
    void lanzaExcepcionSiNoExisteElId() {
        when(repository.findByPayperticId("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByPayperticId("missing"))
                .isInstanceOf(PayPerTicException.class)
                .hasMessageContaining("missing");
    }

    @Test
    void updateCopiaTodosLosCamposYGuarda() {
        PayPerTic existente = PayPerTic.builder().payperticId("id-1").build();
        when(repository.findByPayperticId("id-1")).thenReturn(Optional.of(existente));
        PayPerTic nuevo = PayPerTic.builder()
                .externaltransactionId("ext")
                .conceptId("concept")
                .conceptdescription("desc")
                .payername("Payer")
                .payeremail("payer@example.com")
                .payernumberId("123")
                .uploaddate(desde).duedate(desde).paymentdate(desde).accreditationdate(desde)
                .amount(new BigDecimal("10.00"))
                .arancelrecaudacion(new BigDecimal("1.00"))
                .ivaservicio(new BigDecimal("2.00"))
                .costomediopago(new BigDecimal("3.00"))
                .costofinanciacion(new BigDecimal("4.00"))
                .otroscostos(new BigDecimal("5.00"))
                .impuestosrefacturacion(new BigDecimal("6.00"))
                .totalfactura(new BigDecimal("31.00"))
                .sheet("Hoja")
                .importado((byte) 1)
                .build();

        PayPerTic actualizado = service.update(nuevo, "id-1");

        assertThat(actualizado).isSameAs(existente);
        assertThat(actualizado.getExternaltransactionId()).isEqualTo("ext");
        assertThat(actualizado.getConceptId()).isEqualTo("concept");
        assertThat(actualizado.getAmount()).isEqualByComparingTo("10.00");
        assertThat(actualizado.getTotalfactura()).isEqualByComparingTo("31.00");
        assertThat(actualizado.getSheet()).isEqualTo("Hoja");
        assertThat(actualizado.getImportado()).isEqualTo((byte) 1);
        verify(repository).save(existente);
    }

    @Test
    void updateLanzaSiNoExiste() {
        when(repository.findByPayperticId("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(new PayPerTic(), "missing"))
                .isInstanceOf(PayPerTicException.class);
    }

    @Test
    void saveAllDelegaEnElRepositorio() {
        List<PayPerTic> pagos = List.of(PayPerTic.builder().payperticId("a").build());
        when(repository.saveAll(pagos)).thenReturn(pagos);

        assertThat(service.saveAll(pagos)).isEqualTo(pagos);
    }

    @Test
    void findPendientesFiltraLosYaImportados() {
        PayPerTic pendienteNull = PayPerTic.builder().payperticId("null").importado(null).build();
        PayPerTic pendiente = PayPerTic.builder().payperticId("pendiente").importado((byte) 0).build();
        PayPerTic importado = PayPerTic.builder().payperticId("importado").importado((byte) 1).build();
        when(repository.findAllByPaymentdateBetween(desde, hasta))
                .thenReturn(List.of(pendienteNull, pendiente, importado));

        assertThat(service.findPendientesByPeriodo(desde, hasta))
                .extracting(PayPerTic::getPayperticId)
                .containsExactly("null", "pendiente");
    }

    @Test
    void marcarImportadoActualizaLaFila() {
        PayPerTic pago = PayPerTic.builder().payperticId("id-1").importado((byte) 0).build();
        when(repository.findById("id-1")).thenReturn(Optional.of(pago));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.marcarImportado("id-1");

        ArgumentCaptor<PayPerTic> captor = ArgumentCaptor.forClass(PayPerTic.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getImportado()).isEqualTo((byte) 1);
    }

    @Test
    void marcarImportadoLanzaSiNoExiste() {
        when(repository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.marcarImportado("missing"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("missing");
    }

}

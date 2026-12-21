package um.tesoreria.core.hexagonal.contratos.contrato.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFactura;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoFacturaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;
import um.tesoreria.core.util.CuitTool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratoAcreditacionServiceTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-12-01T00:00:00Z");
    private static final String CBU_SANTANDER = "0720000000000000000000";

    @Mock
    private ContratoService contratoService;
    @Mock
    private ContratoFacturaUseCase contratoFacturaService;
    @Mock
    private ContratoExternoGateway externo;
    @InjectMocks
    private ContratoAcreditacionService service;

    @Test
    void previsualizarAceptaPersonaConCbuSantander() {
        when(contratoFacturaService.findAllPendiente()).thenReturn(List.of(factura()));
        when(externo.findAllPersonasSantander()).thenReturn(List.of(
                persona("27123456789", CBU_SANTANDER)));
        when(contratoService.getContratosByPersona(new BigDecimal("100"), 2))
                .thenReturn(List.of(Contrato.builder().contratoId(7L).build()));

        var result = service.previsualizar(FECHA, 1, 2026, 12);

        assertThat(result.cantidad()).isEqualTo(1);
        assertThat(result.total()).isEqualByComparingTo("150");
        assertThat(result.rechazos()).isEmpty();
        assertThat(result.aceptados()).singleElement().satisfies(a -> {
            assertThat(a.uniqueId()).isEqualTo(5L);
            assertThat(a.cuil()).hasSize(11);
            assertThat(a.cbu()).isEqualTo(CuitTool.normalizar(CBU_SANTANDER));
            assertThat(a.cbuPersistido()).isEqualTo(CuitTool.normalizar(CBU_SANTANDER));
            assertThat(a.importe()).isEqualByComparingTo("150");
        });
        verify(contratoFacturaService, never()).acreditarFacturas(any(), any(), any(), any());
    }

    @Test
    void previsualizarRechazaCbuNoSantander() {
        when(contratoFacturaService.findAllPendiente()).thenReturn(List.of(factura()));
        when(externo.findAllPersonasSantander()).thenReturn(List.of(
                persona("27123456789", "0110000000000000000000")));
        when(contratoService.getContratosByPersona(new BigDecimal("100"), 2))
                .thenReturn(List.of(Contrato.builder().contratoId(7L).build()));

        var result = service.previsualizar(FECHA, 1, 2026, 12);

        assertThat(result.aceptados()).isEmpty();
        assertThat(result.rechazos()).singleElement()
                .satisfies(r -> assertThat(r.motivo()).isEqualTo("CBU no Santander"));
    }

    @Test
    void generarEmiteArchivoYAcreditaLasFacturas() {
        when(contratoFacturaService.findAllPendiente()).thenReturn(List.of(factura()));
        when(externo.findAllPersonasSantander()).thenReturn(List.of(
                persona("27123456789", CBU_SANTANDER)));
        when(contratoService.getContratosByPersona(new BigDecimal("100"), 2))
                .thenReturn(List.of(Contrato.builder().contratoId(7L).build()));

        var result = service.generar(FECHA, 1, 2026, 12);

        assertThat(result.contenido()).isNotEmpty();
        verify(contratoFacturaService).acreditarFacturas(List.of(9L), FECHA, 1,
                CuitTool.normalizar(CBU_SANTANDER));
    }

    @Test
    void anularDelegaElAnulacionDeEnvio() {
        assertThat(service.anular(FECHA, 1)).isTrue();
        verify(contratoFacturaService).anularEnvio(FECHA, 1);
    }

    private static ContratoFactura factura() {
        return ContratoFactura.builder().contratofacturaId(9L).contratoId(7L)
                .importe(new BigDecimal("150")).pendiente((byte) 1).excluido((byte) 0).build();
    }

    private static ContratoPersonaData persona(String cuit, String cbu) {
        return new ContratoPersonaData(5L, new BigDecimal("100"), 2, "Perez", "Ana", "F", cuit, cbu);
    }
}

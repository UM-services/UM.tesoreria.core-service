package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaEnvioPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaLoteAuditoriaPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaRepository;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturacionElectronicaServiceTest {

    @Mock
    private FacturacionElectronicaRepository repository;
    @Mock
    private FacturacionElectronicaLoteAuditoriaPort auditoriaPort;
    @Mock
    private FacturacionElectronicaEnvioPort envioPort;

    @InjectMocks
    private FacturacionElectronicaService service;

    @Test
    void elAltaMasivaPersisteElLoteDentroDeUnScopeDeResumen() {
        List<FacturacionElectronica> facturas = List.of(factura(1L), factura(2L));
        when(auditoriaPort.ejecutarEnLote(eq("facturacion-electronica-lote"), any()))
                .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(1)).get());
        when(repository.saveAll(facturas)).thenReturn(facturas);

        assertThat(service.addAll(facturas)).isEqualTo(facturas);

        verify(auditoriaPort).ejecutarEnLote(eq("facturacion-electronica-lote"), any());
        verify(repository).saveAll(facturas);
        verify(envioPort).crearPendientes(List.of(1L, 2L));
    }

    @Test
    void unLoteVacioNoAbreScopeNiTocaLaBase() {
        assertThat(service.addAll(List.of())).isEmpty();

        verify(auditoriaPort, never()).ejecutarEnLote(any(), any());
        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void rechazaLotesMayoresAlMaximoDelServicio() {
        List<FacturacionElectronica> facturas = IntStream.rangeClosed(1, FacturacionElectronicaService.MAX_LOTE + 1)
                .mapToObj(this::factura)
                .toList();

        assertThatThrownBy(() -> service.addAll(facturas))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private FacturacionElectronica factura(long chequeraPagoId) {
        return FacturacionElectronica.builder()
                .facturacionElectronicaId(chequeraPagoId)
                .chequeraPagoId(chequeraPagoId)
                .build();
    }
}

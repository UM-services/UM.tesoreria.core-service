package um.tesoreria.core.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.repository.FacturacionElectronicaRepository;

import java.util.List;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturacionElectronicaServiceTest {

    @Mock
    private FacturacionElectronicaRepository repository;
    @Mock
    private EnvioFacturacionRepository envioFacturacionRepository;
    @Mock
    private AuditBulkService auditBulkService;
    @Mock
    private AuditBulkScope scope;

    @InjectMocks
    private FacturacionElectronicaService service;

    @Test
    void elAltaMasivaPersisteElLoteDentroDeUnScopeDeResumen() {
        List<FacturacionElectronica> facturas = List.of(factura(1L), factura(2L));
        when(auditBulkService.begin(any())).thenReturn(scope);
        when(repository.saveAll(facturas)).thenReturn(facturas);

        assertThat(service.addAll(facturas)).isEqualTo(facturas);

        verify(repository).saveAll(facturas);
        verify(scope).close();
    }

    @Test
    void unLoteVacioNoAbreScopeNiTocaLaBase() {
        assertThat(service.addAll(List.of())).isEmpty();

        verify(auditBulkService, never()).begin(any());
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
        return FacturacionElectronica.builder().chequeraPagoId(chequeraPagoId).build();
    }

}

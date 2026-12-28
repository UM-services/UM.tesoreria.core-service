package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ChequeraFacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DelegacionFacturacionElectronicaServiceTest {

    private final DelegacionFacturacionElectronicaRepository repository =
            mock(DelegacionFacturacionElectronicaRepository.class);
    private final DelegacionFacturacionElectronicaService service =
            new DelegacionFacturacionElectronicaService(repository);

    @Test
    void findByChequeraReturnsDomainOrThrows() {
        var expected = DelegacionFacturacionElectronica.builder().chequeraId(4L).cuit("20-1").build();
        when(repository.findByChequeraId(4L)).thenReturn(Optional.of(expected));
        when(repository.findByChequeraId(5L)).thenReturn(Optional.empty());

        assertThat(service.findByChequeraId(4L)).isSameAs(expected);
        assertThatThrownBy(() -> service.findByChequeraId(5L))
                .isInstanceOf(ChequeraFacturacionElectronicaException.class)
                .hasMessage("Cannot find ChequeraFacturacionElectronica ChequeraId=5");
    }

    @Test
    void addClearsIdAndUpdateForcesPathId() {
        var solicitud = DelegacionFacturacionElectronica.builder().chequeraFacturacionElectronicaId(99L)
                .chequeraId(1L).build();
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.add(solicitud).getChequeraFacturacionElectronicaId()).isNull();
        assertThat(service.update(solicitud, 7L).getChequeraFacturacionElectronicaId()).isEqualTo(7L);
        verify(repository, org.mockito.Mockito.times(2)).save(solicitud);
    }

    @Test
    void deleteDelegatesById() {
        service.deleteByChequeraFacturacionElectronicaId(8L);
        verify(repository).deleteById(8L);
    }
}

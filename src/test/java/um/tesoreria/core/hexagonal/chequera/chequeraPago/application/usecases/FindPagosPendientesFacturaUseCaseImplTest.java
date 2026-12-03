package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.service.FacturacionElectronicaService;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPagosPendientesFacturaUseCaseImplTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 10, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock
    ChequeraPagoRepository repository;

    @Mock
    FacturacionElectronicaService facturacionElectronicaService;

    FindPagosPendientesFacturaUseCaseImpl useCase;

    @BeforeEach
    void preparar() {
        useCase = new FindPagosPendientesFacturaUseCaseImpl(repository, facturacionElectronicaService);
    }

    @Test
    void consultaElDiaConTopeExclusivoEnLaMedianocheSiguiente() {
        when(repository.findPendientesFactura(FECHA, FECHA.plusDays(1), 2)).thenReturn(List.of());
        when(facturacionElectronicaService.findAllByChequeraPagoIds(any())).thenReturn(List.of());

        assertThat(useCase.findPagosPendientesFactura(FECHA)).isEmpty();

        verify(repository).findPendientesFactura(FECHA, FECHA.plusDays(1), 2);
    }

}

package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.model.FacturacionElectronica;
import um.tesoreria.core.service.FacturacionElectronicaService;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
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

        assertThat(useCase.findPagosPendientesFactura(FECHA)).isEmpty();

        verify(repository).findPendientesFactura(FECHA, FECHA.plusDays(1), 2);
        verify(facturacionElectronicaService, never()).findAllByChequeraPagoIds(anyList());
    }

    @Test
    void enUnRangoConsultaUnaSolaVezYExcluyeLosYaFacturados() {
        var facturado = pago(1L);
        var pendiente = pago(2L);
        OffsetDateTime hasta = FECHA.plusDays(90);

        when(repository.findPendientesFactura(FECHA, hasta, 2)).thenReturn(List.of(facturado, pendiente));
        when(facturacionElectronicaService.findAllByChequeraPagoIds(List.of(1L, 2L)))
                .thenReturn(List.of(factura(1L)));

        assertThat(useCase.findPagosPendientesFactura(FECHA, hasta))
                .extracting(ChequeraPago::getChequeraPagoId)
                .containsExactly(2L);
    }

    @Test
    void rechazaUnRangoInvertido() {
        assertThatThrownBy(() -> useCase.findPagosPendientesFactura(FECHA, FECHA))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private ChequeraPago pago(Long id) {
        return ChequeraPago.builder().chequeraPagoId(id).build();
    }

    private FacturacionElectronica factura(Long chequeraPagoId) {
        return FacturacionElectronica.builder().chequeraPagoId(chequeraPagoId).build();
    }

}

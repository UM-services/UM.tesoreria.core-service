package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetDetalleFacturacionElectronicaUseCaseImplTest {

    private static final Long USER_ID = 5L;
    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;

    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);
    private final FacturacionElectronicaDataPort dataPort = mock(FacturacionElectronicaDataPort.class);
    private final DelegacionFacturacionElectronicaRepository delegacionRepository =
            mock(DelegacionFacturacionElectronicaRepository.class);

    private final GetDetalleFacturacionElectronicaUseCaseImpl useCase =
            new GetDetalleFacturacionElectronicaUseCaseImpl(sedeAccessPort, dataPort, delegacionRepository);

    @Test
    void devuelveDetalleConDelegacionRecibosYPagos() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(DatosChequera.builder()
                        .chequeraId(55L)
                        .facultadId(FACULTAD_ID)
                        .tipoChequeraId(TIPO_CHEQUERA_ID)
                        .chequeraSerieId(CHEQUERA_SERIE_ID)
                        .build()));
        when(delegacionRepository.findByChequeraId(55L))
                .thenReturn(Optional.of(DelegacionFacturacionElectronica.builder()
                        .chequeraFacturacionElectronicaId(9L)
                        .chequeraId(55L)
                        .cuit("20123456789")
                        .condicionIva("Consumidor Final")
                        .build()));
        when(dataPort.findPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(List.of(PagoFacturacionElectronica.builder().chequeraPagoId(7L).build()));
        when(dataPort.findRecibosByPagoIds(List.of(7L)))
                .thenReturn(List.of(ReciboFacturacionElectronica.builder()
                        .facturacionElectronicaId(12L)
                        .chequeraPagoId(7L)
                        .build()));

        DetalleFacturacionElectronica detalle = useCase.get(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID,
                CHEQUERA_SERIE_ID);

        verify(sedeAccessPort).validarChequera(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);
        assertThat(detalle.getDelegacion()).isNotNull();
        assertThat(detalle.getDelegacion().getChequeraFacturacionElectronicaId()).isEqualTo(9L);
        assertThat(detalle.getRecibos()).hasSize(1);
        assertThat(detalle.getPagos()).hasSize(1);
    }

    @Test
    void devuelveDelegacionNullYNoBuscaRecibosSiNoHayPagos() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(DatosChequera.builder().chequeraId(55L).build()));
        when(delegacionRepository.findByChequeraId(55L)).thenReturn(Optional.empty());
        when(dataPort.findPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID)).thenReturn(List.of());

        DetalleFacturacionElectronica detalle = useCase.get(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID,
                CHEQUERA_SERIE_ID);

        assertThat(detalle.getDelegacion()).isNull();
        assertThat(detalle.getRecibos()).isEmpty();
        assertThat(detalle.getPagos()).isEmpty();
        verify(dataPort, never()).findRecibosByPagoIds(List.of());
    }

    @Test
    void lanzaNotFoundSiNoExisteLaChequera() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.get(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .isInstanceOf(FacturacionElectronicaChequeraNotFoundException.class);
    }
}

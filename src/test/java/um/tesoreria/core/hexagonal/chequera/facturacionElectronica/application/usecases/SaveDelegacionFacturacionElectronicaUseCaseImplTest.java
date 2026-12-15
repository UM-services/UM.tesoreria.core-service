package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronicaSolicitud;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.ValidadorEmailPort;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SaveDelegacionFacturacionElectronicaUseCaseImplTest {

    private static final Long USER_ID = 5L;
    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 100L;

    private final SedeAccessPort sedeAccessPort = mock(SedeAccessPort.class);
    private final FacturacionElectronicaDataPort dataPort = mock(FacturacionElectronicaDataPort.class);
    private final DelegacionFacturacionElectronicaRepository repository =
            mock(DelegacionFacturacionElectronicaRepository.class);
    private final ValidadorEmailPort emailPort = mock(ValidadorEmailPort.class);

    private final SaveDelegacionFacturacionElectronicaUseCaseImpl useCase =
            new SaveDelegacionFacturacionElectronicaUseCaseImpl(sedeAccessPort, dataPort, repository, emailPort);

    private void chequera() {
        when(dataPort.findChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(DatosChequera.builder().chequeraId(55L).build()));
    }

    @Test
    void creaDelegacionNormalizandoCuitYGuardandoSinGuiones() {
        chequera();
        when(repository.findByChequeraId(55L)).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(invocation -> {
            DelegacionFacturacionElectronica d = invocation.getArgument(0);
            return DelegacionFacturacionElectronica.builder()
                    .chequeraFacturacionElectronicaId(9L)
                    .chequeraId(d.getChequeraId())
                    .cuit(d.getCuit())
                    .razonSocial(d.getRazonSocial())
                    .domicilio(d.getDomicilio())
                    .email(d.getEmail())
                    .condicionIva(d.getCondicionIva())
                    .build();
        });

        DelegacionFacturacionElectronica resultado = useCase.save(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID,
                CHEQUERA_SERIE_ID, new DelegacionFacturacionElectronicaSolicitud(
                        " 20-12345678-9 ", "  Razón  ", " Calle 1 ", "  ", " Consumidor Final "));

        verify(sedeAccessPort).validarChequera(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);
        ArgumentCaptor<DelegacionFacturacionElectronica> captor =
                ArgumentCaptor.forClass(DelegacionFacturacionElectronica.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getChequeraFacturacionElectronicaId()).isNull();
        assertThat(captor.getValue().getChequeraId()).isEqualTo(55L);
        assertThat(captor.getValue().getCuit()).isEqualTo("20123456789");
        assertThat(captor.getValue().getRazonSocial()).isEqualTo("Razón");
        assertThat(captor.getValue().getDomicilio()).isEqualTo("Calle 1");
        assertThat(captor.getValue().getEmail()).isEmpty();
        assertThat(captor.getValue().getCondicionIva()).isEqualTo("Consumidor Final");
        verify(emailPort, never()).esValido(any());
        assertThat(resultado.getChequeraFacturacionElectronicaId()).isEqualTo(9L);
    }

    @Test
    void actualizaDelegacionExistenteConservandoId() {
        chequera();
        when(repository.findByChequeraId(55L)).thenReturn(Optional.of(
                DelegacionFacturacionElectronica.builder()
                        .chequeraFacturacionElectronicaId(9L)
                        .chequeraId(55L)
                        .build()));
        when(emailPort.esValido("ana@example.com")).thenReturn(true);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        useCase.save(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new DelegacionFacturacionElectronicaSolicitud("20-1", "R", "D", "ana@example.com", "Exento"));

        ArgumentCaptor<DelegacionFacturacionElectronica> captor =
                ArgumentCaptor.forClass(DelegacionFacturacionElectronica.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getChequeraFacturacionElectronicaId()).isEqualTo(9L);
        assertThat(captor.getValue().getEmail()).isEqualTo("ana@example.com");
    }

    @Test
    void rechazaEmailInvalidoSiNoEstaVacio() {
        chequera();
        when(emailPort.esValido("mal")).thenReturn(false);

        assertThatThrownBy(() -> useCase.save(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new DelegacionFacturacionElectronicaSolicitud("1", "R", "D", "mal", "Exento")))
                .isInstanceOf(FacturacionElectronicaChequeraException.class)
                .hasMessageContaining("e-mail NO Válido");
        verify(repository, never()).save(any());
    }

    @Test
    void exigeCondicionIva() {
        chequera();

        assertThatThrownBy(() -> useCase.save(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new DelegacionFacturacionElectronicaSolicitud("1", "R", "D", "", " ")))
                .isInstanceOf(FacturacionElectronicaChequeraException.class)
                .hasMessageContaining("Condición IVA");
        verify(repository, never()).save(any());
    }

    @Test
    void rechazaCondicionIvaFueraDeLaLista() {
        chequera();

        assertThatThrownBy(() -> useCase.save(USER_ID, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                new DelegacionFacturacionElectronicaSolicitud("1", "R", "D", "", "Otra")))
                .isInstanceOf(FacturacionElectronicaChequeraException.class)
                .hasMessageContaining("Condición IVA inválida");
        verify(repository, never()).save(any());
    }
}

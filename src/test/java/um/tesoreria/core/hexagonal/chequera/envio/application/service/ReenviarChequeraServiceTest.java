package um.tesoreria.core.hexagonal.chequera.envio.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitud;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudCreacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioSedeAccessGateway;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReenviarChequeraServiceTest {

    private static final Long CHEQUERA_ID = 331541L;
    private static final UUID SOLICITUD_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Long USER_ID = 64L;

    @Mock
    private EnvioSolicitudService envioSolicitudService;
    @Mock
    private EnvioChequeraGateway gateway;
    @Mock
    private EnvioSedeAccessGateway sedeAccessGateway;

    @InjectMocks
    private ReenviarChequeraService service;

    @Test
    void reactivaLaSolicitudCuandoLaChequeraYaFueEnviada() {
        EnvioChequeraSerie serie = serie();
        EnvioSolicitud enviada = solicitud(EnvioSolicitudEstado.ENVIADO);
        EnvioSolicitud reactivada = solicitud(EnvioSolicitudEstado.PENDIENTE);
        when(gateway.findSerieByChequeraId(CHEQUERA_ID)).thenReturn(serie);
        when(sedeAccessGateway.validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L)).thenReturn("vtorre");
        when(envioSolicitudService.crear(serie, null, "MANUAL", "vtorre"))
                .thenReturn(new EnvioSolicitudCreacion(enviada, false));
        when(envioSolicitudService.reactivar(SOLICITUD_ID, "vtorre")).thenReturn(reactivada);
        when(envioSolicitudService.consultar(SOLICITUD_ID)).thenReturn(reactivada);

        EnvioSolicitud resultado = service.reenviar(CHEQUERA_ID, Boolean.TRUE, Boolean.TRUE, USER_ID);

        assertThat(resultado).isSameAs(reactivada);
        verify(envioSolicitudService).reactivar(SOLICITUD_ID, "vtorre");
        verify(gateway).actualizarBarras(15, 400, 1567L);
        verify(gateway).enviarChequeraIndividual(15, 400, 1567L, 1, true, true);
        verify(sedeAccessGateway).validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L);
    }

    @Test
    void noReactivaCuandoEsElPrimerEnvio() {
        EnvioChequeraSerie serie = serie();
        EnvioSolicitud pendiente = solicitud(EnvioSolicitudEstado.PENDIENTE);
        when(gateway.findSerieByChequeraId(CHEQUERA_ID)).thenReturn(serie);
        when(sedeAccessGateway.validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L)).thenReturn("vtorre");
        when(envioSolicitudService.crear(serie, null, "MANUAL", "vtorre"))
                .thenReturn(new EnvioSolicitudCreacion(pendiente, true));
        when(envioSolicitudService.consultar(SOLICITUD_ID)).thenReturn(pendiente);

        EnvioSolicitud resultado = service.reenviar(CHEQUERA_ID, null, null, USER_ID);

        assertThat(resultado).isSameAs(pendiente);
        verify(envioSolicitudService, never()).reactivar(any(), any());
        verify(gateway).enviarChequeraIndividual(15, 400, 1567L, 1, false, false);
        verify(gateway, never()).actualizarBarras(any(), any(), any());
    }

    @Test
    void noActualizaBarrasSiNoSePideImprimirConCodigoDeBarras() {
        EnvioChequeraSerie serie = serie();
        EnvioSolicitud pendiente = solicitud(EnvioSolicitudEstado.PENDIENTE);
        when(gateway.findSerieByChequeraId(CHEQUERA_ID)).thenReturn(serie);
        when(sedeAccessGateway.validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L)).thenReturn("vtorre");
        when(envioSolicitudService.crear(serie, null, "MANUAL", "vtorre"))
                .thenReturn(new EnvioSolicitudCreacion(pendiente, true));
        when(envioSolicitudService.consultar(SOLICITUD_ID)).thenReturn(pendiente);

        service.reenviar(CHEQUERA_ID, Boolean.TRUE, Boolean.FALSE, USER_ID);

        verify(gateway, never()).actualizarBarras(any(), any(), any());
        verify(gateway).enviarChequeraIndividual(15, 400, 1567L, 1, true, false);
    }

    @Test
    void cortaCuandoElEnvioEstaEnCurso() {
        EnvioChequeraSerie serie = serie();
        when(gateway.findSerieByChequeraId(CHEQUERA_ID)).thenReturn(serie);
        when(sedeAccessGateway.validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L)).thenReturn("vtorre");
        when(envioSolicitudService.crear(serie, null, "MANUAL", "vtorre"))
                .thenReturn(new EnvioSolicitudCreacion(solicitud(EnvioSolicitudEstado.ENVIANDO), false));
        when(envioSolicitudService.reactivar(SOLICITUD_ID, "vtorre"))
                .thenThrow(new EnvioException("ENVIO_EN_CURSO", "El envío está en curso"));

        assertThatThrownBy(() -> service.reenviar(CHEQUERA_ID, null, null, USER_ID))
                .isInstanceOf(EnvioException.class)
                .hasMessageContaining("en curso");

        verify(gateway, never()).enviarChequeraIndividual(any(), any(), any(), any(),
                org.mockito.ArgumentMatchers.anyBoolean(), org.mockito.ArgumentMatchers.anyBoolean());
        verify(gateway, never()).actualizarBarras(any(), any(), any());
    }

    @Test
    void exigeLaChequera() {
        assertThatThrownBy(() -> service.reenviar(null, null, null, USER_ID))
                .isInstanceOf(EnvioException.class)
                .hasMessageContaining("chequera");

        verify(gateway, never()).findSerieByChequeraId(any());
    }

    @Test
    void validaLaSedeAntesDePublicar() {
        EnvioChequeraSerie serie = serie();
        when(gateway.findSerieByChequeraId(CHEQUERA_ID)).thenReturn(serie);
        when(sedeAccessGateway.validarChequeraYObtenerLogin(USER_ID, 15, 400, 1567L))
                .thenThrow(new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.FORBIDDEN, "La chequera pertenece a otra sede"));

        assertThatThrownBy(() -> service.reenviar(CHEQUERA_ID, null, null, USER_ID))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);

        verifyNoInteractions(envioSolicitudService);
        verify(gateway, never()).enviarChequeraIndividual(any(), any(), any(), any(),
                org.mockito.ArgumentMatchers.anyBoolean(), org.mockito.ArgumentMatchers.anyBoolean());
        verify(gateway, never()).actualizarBarras(any(), any(), any());
    }

    private static EnvioChequeraSerie serie() {
        return EnvioChequeraSerie.builder()
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(1567L)
                .alternativaId(1)
                .lectivoId(37)
                .enviado((byte) 1)
                .build();
    }

    private static EnvioSolicitud solicitud(EnvioSolicitudEstado estado) {
        return EnvioSolicitud.builder()
                .solicitudId(SOLICITUD_ID)
                .chequeraId(CHEQUERA_ID)
                .facultadId(15)
                .tipoChequeraId(400)
                .chequeraSerieId(1567L)
                .lectivoId(37)
                .origen("MANUAL")
                .dedupeKey("CHEQUERA:" + CHEQUERA_ID)
                .estado(estado)
                .intentos(0)
                .enviadoAt(estado == EnvioSolicitudEstado.ENVIADO ? OffsetDateTime.now(ZoneOffset.UTC) : null)
                .build();
    }

}

package um.tesoreria.core.hexagonal.notificacion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import um.tesoreria.core.hexagonal.notificacion.domain.model.ComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.CorreoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.DomicilioNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.PersonaSuspendidoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorComprobanteNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ProveedorValorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorMovimientoNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.model.ValorNotificacion;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionGateway;

class NotificacionServiceTest {

    private NotificacionGateway gateway;
    private NotificacionService service;

    @BeforeEach
    void setUp() {
        gateway = mock(NotificacionGateway.class);
        service = new NotificacionService(gateway);
    }

    @Test
    void deudorSuspendidoSinDomicilioNoPublicaYDevuelveSinCorreos() {
        PersonaSuspendidoNotificacion persona = PersonaSuspendidoNotificacion.builder()
                .personaSuspendidoId(7L).personaId(BigDecimal.TEN).documentoId(2).facultadId(1)
                .geograficaId(1).build();
        when(gateway.findDomicilio(BigDecimal.TEN, 2)).thenReturn(Optional.empty());

        assertThat(service.notifyDeudorSuspendido(persona)).isEqualTo(NotificacionService.MENSAJE_SIN_CORREOS);
        verify(gateway, never()).publicarCorreo(any());
    }

    @Test
    void deudorSuspendidoPublicaElCorreoConDestinatariosFacultadYReferencia() {
        PersonaSuspendidoNotificacion persona = PersonaSuspendidoNotificacion.builder()
                .personaSuspendidoId(7L).personaId(BigDecimal.TEN).documentoId(2).facultadId(1)
                .geograficaId(1).build();
        when(gateway.findDomicilio(BigDecimal.TEN, 2)).thenReturn(Optional.of(
                new DomicilioNotificacion("alumno@um.edu.ar", "institucional@um.edu.ar")));
        when(gateway.findFacultadNombre(1)).thenReturn("Facultad de Ingeniería");

        String result = service.notifyDeudorSuspendido(persona);

        ArgumentCaptor<CorreoNotificacion> captor = ArgumentCaptor.forClass(CorreoNotificacion.class);
        verify(gateway).publicarCorreo(captor.capture());
        CorreoNotificacion correo = captor.getValue();
        assertThat(result).isEqualTo(NotificacionService.MENSAJE_ENVIO);
        assertThat(correo.getRemitente()).isEqualTo("NOTIFICACION");
        assertThat(correo.getPara()).containsExactly("alumno@um.edu.ar", "institucional@um.edu.ar");
        assertThat(correo.getReplyTo()).isEqualTo("no-reply@um.edu.ar");
        assertThat(correo.getAsunto()).isEqualTo("Notificación Deuda");
        assertThat(correo.getCuerpo()).contains("Estimad@ Estudiante:", "tesoreria@um.edu.ar",
                "Secretaría de la Facultad de Ingeniería.");
        assertThat(correo.getReferenciaTipo()).isEqualTo("PERSONA_SUSPENDIDO");
        assertThat(correo.getReferenciaId()).isEqualTo("7");
    }

    @Test
    void deudorSuspendidoResuelveLaReferenciaPorUniqueSiFaltaElId() {
        PersonaSuspendidoNotificacion persona = PersonaSuspendidoNotificacion.builder()
                .personaId(BigDecimal.TEN).documentoId(2).facultadId(1).geograficaId(1).build();
        when(gateway.findDomicilio(BigDecimal.TEN, 2)).thenReturn(Optional.of(
                new DomicilioNotificacion("alumno@um.edu.ar", null)));
        when(gateway.findFacultadNombre(1)).thenReturn("Facultad");
        when(gateway.findPersonaSuspendidoIdByUnique(BigDecimal.TEN, 2)).thenReturn(Optional.of(7L));

        service.notifyDeudorSuspendido(persona);

        ArgumentCaptor<CorreoNotificacion> captor = ArgumentCaptor.forClass(CorreoNotificacion.class);
        verify(gateway).publicarCorreo(captor.capture());
        assertThat(captor.getValue().getReferenciaId()).isEqualTo("7");
    }

    @Test
    void pagoProveedorConOrdenInexistenteOProveedorSinCorreoDevuelveElErrorLegacy() {
        when(gateway.findProveedorMovimiento(55L)).thenReturn(Optional.empty());
        assertThat(service.notifyPagoProveedor(55L)).isEqualTo("ERROR: No Existe Orden de Pago");

        when(gateway.findProveedorMovimiento(55L)).thenReturn(Optional.of(movimiento(55L, 8, 1, 14, 126L)));
        when(gateway.findProveedor(8)).thenReturn(Optional.empty());
        assertThat(service.notifyPagoProveedor(55L)).isEqualTo("ERROR: No Existe Proveedor");

        when(gateway.findProveedor(8)).thenReturn(Optional.of(new ProveedorNotificacion("Proveedor", "", null)));
        assertThat(service.notifyPagoProveedor(55L)).isEqualTo("ERROR: Proveedor SIN Correo Electrónico");
        verify(gateway, never()).publicarCorreo(any());
    }

    @Test
    void pagoProveedorPublicaElDetalleDeComprobantesYValores() {
        when(gateway.findProveedorMovimiento(55L)).thenReturn(Optional.of(movimiento(55L, 8, 1, 14, 126L)));
        when(gateway.findProveedor(8)).thenReturn(Optional.of(
                new ProveedorNotificacion("Emergencia SRL", "proveedor@test.com", "interno@test.com")));
        when(gateway.findProveedorComprobantesByOrdenPago(55L)).thenReturn(List.of(
                new ProveedorComprobanteNotificacion(100L, new BigDecimal("1500.00"))));
        when(gateway.findProveedorMovimientosByIds(anyList())).thenReturn(List.of(
                movimiento(100L, 8, 1, 14, 126L)));
        when(gateway.findAllComprobantes()).thenReturn(List.of(new ComprobanteNotificacion(1, "Factura B")));
        when(gateway.findProveedorValoresByProveedorMovimientoId(55L)).thenReturn(List.of(
                new ProveedorValorNotificacion(200L)));
        when(gateway.findValorMovimientosByIds(anyList())).thenReturn(List.of(
                new ValorMovimientoNotificacion(200L, 3, "Titular", 77L, fecha(2026, 3, 2),
                        new BigDecimal("1500.00"))));
        when(gateway.findAllValores()).thenReturn(List.of(new ValorNotificacion(3, "Transferencia")));

        String result = service.notifyPagoProveedor(55L);

        ArgumentCaptor<CorreoNotificacion> captor = ArgumentCaptor.forClass(CorreoNotificacion.class);
        verify(gateway).publicarCorreo(captor.capture());
        CorreoNotificacion correo = captor.getValue();
        assertThat(result).isEqualTo(NotificacionService.MENSAJE_ENVIO);
        assertThat(correo.getPara()).containsExactly("proveedor@test.com", "interno@test.com");
        assertThat(correo.getAsunto()).isEqualTo("Notificación Orden Pago");
        assertThat(correo.getCuerpo()).contains("Emergencia SRL:",
                "Comprobante: Factura B - Número: 14-126",
                "Valor: Transferencia Titular - Número: 77");
        assertThat(correo.getReferenciaTipo()).isEqualTo("PROVEEDOR_MOVIMIENTO");
        assertThat(correo.getReferenciaId()).isEqualTo("55");
    }

    private static ProveedorMovimientoNotificacion movimiento(Long id, int proveedorId, int comprobanteId,
                                                               int prefijo, Long numero) {
        return new ProveedorMovimientoNotificacion(id, proveedorId, comprobanteId, prefijo, numero,
                fecha(2026, 3, 1));
    }

    private static OffsetDateTime fecha(int anio, int mes, int dia) {
        return OffsetDateTime.of(anio, mes, dia, 0, 0, 0, 0, ZoneOffset.UTC);
    }

}

package um.tesoreria.core.hexagonal.notificacion.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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
import um.tesoreria.core.hexagonal.notificacion.domain.ports.in.NotificacionUseCase;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionGateway;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificacionService implements NotificacionUseCase {

    public static final String MENSAJE_ENVIO = "Solicitud de envío en proceso";
    public static final String MENSAJE_SIN_CORREOS = "ERROR: Sin correos para ENVIAR";
    private static final String REPLY_TO = "no-reply@um.edu.ar";

    private final NotificacionGateway gateway;

    @Override
    public String notifyDeudorSuspendido(PersonaSuspendidoNotificacion personaSuspendido) {
        String data = "";

        var domicilioOpt = gateway.findDomicilio(personaSuspendido.getPersonaId(),
                personaSuspendido.getDocumentoId());
        if (domicilioOpt.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }
        DomicilioNotificacion domicilio = domicilioOpt.get();

        String facultadNombre = gateway.findFacultadNombre(personaSuspendido.getFacultadId());

        String mails[] = { "tesoreria", "administracion.sr", "tesoreria", "tesoreria", "martin.gigena", "tesoreria" };

        data = "Estimad@ Estudiante:" + (char) 10;
        data = data + (char) 10;
        data = data + "Le informamos que su inscripción al segundo semestre del" + (char) 10;
        data = data + "presente Ciclo Lectivo no pudo realizarse." + (char) 10;
        data = data + (char) 10;
        data = data + "Por favor comunicarse con Tesorería al mail " + mails[personaSuspendido.getGeograficaId() - 1]
                + "@um.edu.ar" + (char) 10;
        data = data + "o a la Secretaría de la " + facultadNombre + "." + (char) 10;
        data = data + (char) 10;
        data = data + "Estamos a su disposición para ayudar en la continuidad de sus estudios." + (char) 10;
        data = data + (char) 10;
        data = data + "Atentamente." + (char) 10;
        data = data + (char) 10;
        data = data + "Universidad de Mendoza" + (char) 10;
        data = data + (char) 10;
        data = data + (char) 10
                + "Por favor no responda este mail, fue generado automáticamente. Su respuesta no será leída."
                + (char) 10;

        List<String> addresses = destinatarios(domicilio);
        if (addresses.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }

        gateway.publicarCorreo(CorreoNotificacion.builder()
                .remitente("NOTIFICACION")
                .para(addresses)
                .replyTo(REPLY_TO)
                .asunto("Notificación Deuda")
                .cuerpo(data)
                .referenciaTipo("PERSONA_SUSPENDIDO")
                .referenciaId(referenciaPersonaSuspendido(personaSuspendido))
                .build());

        return MENSAJE_ENVIO;
    }

    @Override
    public String notifyPagoProveedor(Long proveedorMovimientoId) {
        String data = "";

        var proveedorMovimientoOpt = gateway.findProveedorMovimiento(proveedorMovimientoId);
        if (proveedorMovimientoOpt.isEmpty()) {
            return "ERROR: No Existe Orden de Pago";
        }
        ProveedorMovimientoNotificacion proveedorMovimiento = proveedorMovimientoOpt.get();
        var proveedorOpt = gateway.findProveedor(proveedorMovimiento.proveedorId());
        if (proveedorOpt.isEmpty()) {
            return "ERROR: No Existe Proveedor";
        }
        ProveedorNotificacion proveedor = proveedorOpt.get();

        if (proveedor.email() == null || proveedor.email().isEmpty()) {
            return "ERROR: Proveedor SIN Correo Electrónico";
        }

        List<ProveedorComprobanteNotificacion> proveedorComprobantes = gateway
                .findProveedorComprobantesByOrdenPago(proveedorMovimientoId);
        List<Long> proveedorMovimientoIds = proveedorComprobantes.stream()
                .map(ProveedorComprobanteNotificacion::proveedorMovimientoIdComprobante).collect(Collectors.toList());
        Map<Long, ProveedorMovimientoNotificacion> proveedorMovimientos = gateway
                .findProveedorMovimientosByIds(proveedorMovimientoIds).stream()
                .collect(Collectors.toMap(ProveedorMovimientoNotificacion::proveedorMovimientoId, comprobante -> comprobante));
        Map<Integer, ComprobanteNotificacion> comprobantes = gateway.findAllComprobantes().stream()
                .collect(Collectors.toMap(ComprobanteNotificacion::comprobanteId, comprobante -> comprobante));

        List<ProveedorValorNotificacion> proveedorValors = gateway
                .findProveedorValoresByProveedorMovimientoId(proveedorMovimientoId);
        List<Long> valorMovimientoIds = proveedorValors.stream()
                .map(ProveedorValorNotificacion::valorMovimientoId).collect(Collectors.toList());
        Map<Long, ValorMovimientoNotificacion> valorMovimientos = gateway
                .findValorMovimientosByIds(valorMovimientoIds).stream()
                .collect(Collectors.toMap(ValorMovimientoNotificacion::valorMovimientoId, valor -> valor));
        Map<Integer, ValorNotificacion> valors = gateway.findAllValores().stream()
                .collect(Collectors.toMap(ValorNotificacion::valorId, valor -> valor));

        data = proveedor.razonSocial() + ":" + (char) 10;
        data = data + (char) 10;
        data = data + "Le informamos que los siguientes comprobantes:" + (char) 10;
        data = data + (char) 10;
        for (ProveedorComprobanteNotificacion proveedorComprobante : proveedorComprobantes) {
            ProveedorMovimientoNotificacion movimiento = proveedorMovimientos
                    .get(proveedorComprobante.proveedorMovimientoIdComprobante());
            ComprobanteNotificacion comprobante = comprobantes.get(movimiento.comprobanteId());
            data = data + "          "
                    + MessageFormat.format("Comprobante: {0} - Número: {1}-{2} - Fecha: {3} - Importe: {4}",
                            comprobante.descripcion(), movimiento.prefijo(), movimiento.numeroComprobante(),
                            movimiento.fechaComprobante(), proveedorComprobante.importe())
                    + (char) 10;
        }
        data = data + (char) 10;
        data = data + "Han sido abonados con los siguientes valores:" + (char) 10;
        data = data + (char) 10;
        for (ProveedorValorNotificacion proveedorValor : proveedorValors) {
            ValorMovimientoNotificacion movimiento = valorMovimientos.get(proveedorValor.valorMovimientoId());
            ValorNotificacion valor = valors.get(movimiento.valorId());
            data = data + "          "
                    + MessageFormat.format("Valor: {0} {1} - Número: {2} - Fecha: {3} - Importe: {4}",
                            valor.concepto(), movimiento.nombreTitular(), movimiento.numero(),
                            movimiento.fechaEmision(), movimiento.importe())
                    + (char) 10;
        }
        data = data + (char) 10;
        data = data + "Atentamente." + (char) 10;
        data = data + (char) 10;
        data = data + "Universidad de Mendoza" + (char) 10;
        data = data + (char) 10;
        data = data + (char) 10
                + "Por favor no responda este mail, fue generado automáticamente. Su respuesta no será leída."
                + (char) 10;

        List<String> addresses = new ArrayList<>();
        if (!proveedor.email().isEmpty())
            addresses.add(proveedor.email());
        if (proveedor.emailInterno() != null && !proveedor.emailInterno().isEmpty())
            addresses.add(proveedor.emailInterno());

        if (addresses.isEmpty()) {
            return MENSAJE_SIN_CORREOS;
        }

        gateway.publicarCorreo(CorreoNotificacion.builder()
                .remitente("NOTIFICACION")
                .para(addresses)
                .replyTo(REPLY_TO)
                .asunto("Notificación Orden Pago")
                .cuerpo(data)
                .referenciaTipo("PROVEEDOR_MOVIMIENTO")
                .referenciaId(proveedorMovimientoId == null ? null : proveedorMovimientoId.toString())
                .build());

        return MENSAJE_ENVIO;
    }

    private String referenciaPersonaSuspendido(PersonaSuspendidoNotificacion personaSuspendido) {
        Long personaSuspendidoId = personaSuspendido.getPersonaSuspendidoId();
        if (personaSuspendidoId == null) {
            try {
                personaSuspendidoId = gateway
                        .findPersonaSuspendidoIdByUnique(personaSuspendido.getPersonaId(),
                                personaSuspendido.getDocumentoId())
                        .orElse(null);
            } catch (RuntimeException e) {
                log.warn("No se pudo resolver personaSuspendidoId para la referencia: {}", e.getMessage());
            }
        }
        return personaSuspendidoId == null ? null : personaSuspendidoId.toString();
    }

    private List<String> destinatarios(DomicilioNotificacion domicilio) {
        List<String> direcciones = new ArrayList<>();
        if (domicilio.emailPersonal() != null && !domicilio.emailPersonal().isEmpty()) {
            direcciones.add(domicilio.emailPersonal());
        }
        if (domicilio.emailInstitucional() != null && !domicilio.emailInstitucional().isEmpty()) {
            direcciones.add(domicilio.emailInstitucional());
        }
        return direcciones;
    }

}

package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.client;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.client.tesoreria.facturador.FacturadorConsultarResponse;
import um.tesoreria.core.client.tesoreria.facturador.FacturadorEmitirRequest;
import um.tesoreria.core.client.tesoreria.facturador.FacturadorEmitirResponse;
import um.tesoreria.core.client.tesoreria.facturador.FacturadorFacturacionClient;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturadorAfipException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaConsultaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.SolicitudFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.FacturadorAfipPort;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

@Component
@RequiredArgsConstructor
public class FacturadorAfipAdapter implements FacturadorAfipPort {

    private final FacturadorFacturacionClient client;

    @Override
    public RespuestaFacturacion emitir(SolicitudFacturacion solicitud) {
        try {
            FacturadorEmitirResponse response = client.emitir(FacturadorEmitirRequest.builder()
                    .tipoDocumento(solicitud.getTipoDocumento())
                    .documento(solicitud.getDocumento())
                    .tipoAfip(solicitud.getTipoAfip())
                    .puntoVenta(solicitud.getPuntoVenta())
                    .total(solicitud.getTotal())
                    .neto(solicitud.getNeto())
                    .idCondicionIva(solicitud.getIdCondicionIva())
                    .build());
            if (response == null) {
                throw new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                        "RESPUESTA_VACIA", "El facturador no devolvió respuesta");
            }
            return RespuestaFacturacion.builder()
                    .resultado(response.getResultado())
                    .cae(response.getCae())
                    .vencimientoCae(response.getVencimientoCae())
                    .numeroComprobante(response.getNumeroComprobante())
                    .build();
        } catch (FacturadorAfipException e) {
            throw e;
        } catch (FeignException e) {
            throw clasificar(e, "No se pudo emitir el comprobante");
        } catch (RuntimeException e) {
            throw new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                    "ERROR_INESPERADO", mensaje(e), e);
        }
    }

    @Override
    public RespuestaConsultaFacturacion consultar(Integer tipoAfip, Integer puntoVenta, Long numeroComprobante) {
        try {
            FacturadorConsultarResponse response = client.consultar(tipoAfip, puntoVenta, numeroComprobante);
            if (response == null) {
                throw new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                        "RESPUESTA_VACIA", "El facturador no devolvió respuesta a la consulta");
            }
            return RespuestaConsultaFacturacion.builder()
                    .encontrado(response.isEncontrado())
                    .mensaje(response.getMensaje())
                    .numeroComprobante(response.getNumeroComprobante())
                    .cae(response.getCae())
                    .vencimientoCae(response.getVencimientoCae())
                    .resultado(response.getResultado())
                    .importe(response.getImporte())
                    .documento(response.getDocumento())
                    .build();
        } catch (FacturadorAfipException e) {
            throw e;
        } catch (FeignException e) {
            throw clasificar(e, "No se pudo consultar el comprobante");
        } catch (RuntimeException e) {
            throw new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                    "ERROR_INESPERADO", mensaje(e), e);
        }
    }

    private FacturadorAfipException clasificar(FeignException e, String prefijo) {
        int status = e.status();
        String detalle = prefijo + ": " + mensaje(e);
        if (status >= 400 && status < 500) {
            return new FacturadorAfipException(FacturadorAfipException.Tipo.RECHAZO,
                    "HTTP_" + status, detalle, e);
        }
        if (tieneCausa(e, ConnectException.class) || tieneCausa(e, UnknownHostException.class)) {
            return new FacturadorAfipException(FacturadorAfipException.Tipo.TRANSITORIO,
                    "CONEXION", detalle, e);
        }
        if (tieneCausa(e, SocketTimeoutException.class) || status == 504) {
            return new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                    "TIMEOUT_AFIP", detalle, e);
        }
        if (status == 503 || status == -1) {
            return new FacturadorAfipException(FacturadorAfipException.Tipo.TRANSITORIO,
                    "SERVICIO_NO_DISPONIBLE", detalle, e);
        }
        return new FacturadorAfipException(FacturadorAfipException.Tipo.INCIERTO,
                "HTTP_" + status, detalle, e);
    }

    private boolean tieneCausa(Throwable throwable, Class<? extends Throwable> tipo) {
        Throwable actual = throwable;
        while (actual != null) {
            if (tipo.isInstance(actual)) {
                return true;
            }
            actual = actual.getCause();
        }
        return false;
    }

    private String mensaje(Throwable e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}

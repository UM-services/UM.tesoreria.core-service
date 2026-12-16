package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PreparacionFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.SolicitudFacturacion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Arma la solicitud AFIP y los datos del recibo a persistir respetando el comportamiento legacy:
 * CUIT con razón social si existe delegación; si no, DU con el nombre de la persona y
 * Consumidor Final como condición IVA.
 */
@Component
public class PreparadorFacturacion {

    private static final int TIPO_DOCUMENTO_CUIT = 80;
    private static final int TIPO_DOCUMENTO_DU = 96;
    private static final int ID_CONDICION_IVA = 5;
    private static final String CONDICION_IVA_DEFAULT = "Consumidor Final";

    public PreparacionFacturacion preparar(PagoFacturable pago, DatosFiscalesFacturacion fiscal,
                                            ComprobanteFacturacion comprobante, LocalDate fechaNegocio) {
        if (pago == null || pago.getImporte() == null) {
            throw new FacturacionElectronicaAutomaticaException("Pago sin importe");
        }
        if (comprobante == null || comprobante.getFacturacionElectronica() == 0
                || comprobante.getComprobanteAfipId() == null || comprobante.getPuntoVenta() == null) {
            throw new FacturacionElectronicaAutomaticaException("Comprobante no habilitado para facturación electrónica");
        }

        String cuit = fiscal == null ? "" : normalizar(fiscal.getCuit()).replace("-", "");
        String razonSocial = fiscal == null ? "" : normalizar(fiscal.getRazonSocial());
        String condicionIva = fiscal == null ? "" : normalizar(fiscal.getCondicionIva());
        if (condicionIva.isEmpty()) {
            condicionIva = CONDICION_IVA_DEFAULT;
        }

        int tipoDocumentoAfip;
        String tipoDocumento;
        String apellido;
        String nombre;
        String numeroDocumento;
        if (cuit.isEmpty()) {
            tipoDocumento = "DU";
            tipoDocumentoAfip = TIPO_DOCUMENTO_DU;
            apellido = normalizar(pago.getPersonaApellido());
            nombre = normalizar(pago.getPersonaNombre());
            numeroDocumento = pago.getPersonaId() == null ? "" : pago.getPersonaId().toPlainString();
        } else {
            tipoDocumento = "CUIT";
            tipoDocumentoAfip = TIPO_DOCUMENTO_CUIT;
            apellido = razonSocial;
            nombre = "";
            numeroDocumento = cuit;
        }
        if (numeroDocumento.isBlank()) {
            throw new FacturacionElectronicaAutomaticaException("Pago sin documento del receptor");
        }

        BigDecimal importe = pago.getImporte().setScale(2, RoundingMode.HALF_UP);
        SolicitudFacturacion solicitud = SolicitudFacturacion.builder()
                .tipoDocumento(tipoDocumentoAfip)
                .documento(numeroDocumento)
                .tipoAfip(comprobante.getComprobanteAfipId())
                .puntoVenta(comprobante.getPuntoVenta())
                .total(importe)
                .neto(importe)
                .idCondicionIva(ID_CONDICION_IVA)
                .build();

        return PreparacionFacturacion.builder()
                .solicitud(solicitud)
                .comprobanteId(comprobante.getComprobanteId())
                .personaId(pago.getPersonaId())
                .tipoDocumento(tipoDocumento)
                .apellido(apellido)
                .nombre(nombre)
                .cuit(numeroDocumento)
                .condicionIva(condicionIva)
                .importe(importe)
                .fechaRecibo(OffsetDateTime.of(fechaNegocio, LocalTime.MIDNIGHT, ZoneOffset.UTC))
                .build();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}

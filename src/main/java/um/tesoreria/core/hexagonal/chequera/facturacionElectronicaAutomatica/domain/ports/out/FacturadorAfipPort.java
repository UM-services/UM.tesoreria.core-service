package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaConsultaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.RespuestaFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.SolicitudFacturacion;

public interface FacturadorAfipPort {

    RespuestaFacturacion emitir(SolicitudFacturacion solicitud);

    RespuestaConsultaFacturacion consultar(Integer tipoAfip, Integer puntoVenta, Long numeroComprobante);
}

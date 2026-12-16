package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.FacturaElectronicaRegistro;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface PagoFacturableRepository {

    List<Long> findCandidatos(OffsetDateTime desde, OffsetDateTime hasta, int tipoPagoMinimo, Long afterId, int limite);

    Optional<PagoFacturable> findPago(Long chequeraPagoId);

    Optional<DatosFiscalesFacturacion> findDatosFiscales(Long chequeraId);

    Optional<ComprobanteFacturacion> findComprobante(Integer comprobanteId);

    boolean existeFactura(Long chequeraPagoId);

    Optional<Long> findFacturaId(Long chequeraPagoId);

    Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId);

    FacturaElectronicaRegistro guardarFactura(FacturaElectronicaRegistro factura);
}

package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface FacturacionElectronicaPublicUseCase {

    List<Long> findChequeraPagoIdsFacturados(List<Long> chequeraPagoIds);

    boolean existsByChequeraPagoId(Long chequeraPagoId);

    Optional<Long> findFacturacionElectronicaIdByChequeraPagoId(Long chequeraPagoId);

    Optional<Long> findUltimoNumeroComprobante(Integer comprobanteId);

    Optional<DelegacionFacturacionElectronica> findDelegacionByChequeraId(Long chequeraId);

    FacturacionElectronica addFacturacion(FacturacionElectronicaSolicitud solicitud);

    record FacturacionElectronicaSolicitud(
            Long chequeraPagoId,
            Integer comprobanteId,
            Long numeroComprobante,
            BigDecimal personaId,
            String tipoDocumento,
            String apellido,
            String nombre,
            String cuit,
            String condicionIva,
            BigDecimal importe,
            String cae,
            OffsetDateTime fechaRecibo,
            OffsetDateTime fechaVencimientoCae) {
    }
}

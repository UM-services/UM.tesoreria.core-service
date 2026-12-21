package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.FacturacionElectronica;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface FacturacionElectronicaRepository {

    List<FacturacionElectronica> findAllByChequeraPagoIdIn(List<Long> chequeraPagoIds);

    List<FacturacionElectronica> findAllByFechaReciboBetween(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

    Optional<FacturacionElectronica> findByFacturacionElectronicaId(Long facturacionElectronicaId);

    Optional<FacturacionElectronica> findByChequeraPagoId(Long chequeraPagoId);

    boolean existsByChequeraPagoId(Long chequeraPagoId);

    Optional<FacturacionElectronica> findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(
            Integer comprobanteId);

    FacturacionElectronica save(FacturacionElectronica facturacionElectronica);

    List<FacturacionElectronica> saveAll(List<FacturacionElectronica> facturaciones);
}

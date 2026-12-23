package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.FacturacionElectronicaEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaFacturacionElectronicaRepository extends JpaRepository<FacturacionElectronicaEntity, Long> {

    List<FacturacionElectronicaEntity> findAllByChequeraPagoIdIn(List<Long> chequeraPagoIds);

    List<FacturacionElectronicaEntity> findAllByFechaReciboBetweenOrderByFechaReciboAscFacturacionElectronicaIdAsc(
            OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

    Optional<FacturacionElectronicaEntity> findByFacturacionElectronicaId(Long facturacionElectronicaId);

    Optional<FacturacionElectronicaEntity> findByChequeraPagoId(Long chequeraPagoId);

    boolean existsByChequeraPagoId(Long chequeraPagoId);

    Optional<FacturacionElectronicaEntity> findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc(
            Integer comprobanteId);
}

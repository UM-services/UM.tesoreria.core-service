package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ChequeraFacturacionElectronicaEntity;

import java.util.Optional;

@Repository
public interface JpaChequeraFacturacionElectronicaRepository extends JpaRepository<ChequeraFacturacionElectronicaEntity, Long> {

    Optional<ChequeraFacturacionElectronicaEntity> findByChequeraId(Long chequeraId);

    Optional<ChequeraFacturacionElectronicaEntity> findByChequeraFacturacionElectronicaId(Long chequeraFacturacionElectronicaId);

    void deleteByChequeraFacturacionElectronicaId(Long chequeraFacturacionElectronicaId);

}

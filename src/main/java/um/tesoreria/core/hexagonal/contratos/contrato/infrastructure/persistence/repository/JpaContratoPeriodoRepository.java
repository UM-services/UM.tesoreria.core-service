package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoPeriodoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaContratoPeriodoRepository extends JpaRepository<ContratoPeriodoEntity, Long> {
    List<ContratoPeriodoEntity> findAllByContratoId(Long contratoId);
    List<ContratoPeriodoEntity> findAllByContratoFacturaId(Long contratoFacturaId);
    List<ContratoPeriodoEntity> findAllByContratoIdAndContratoFacturaIdIsNullAndContratoChequeIdIsNull(
            Long contratoId);
    List<ContratoPeriodoEntity> findAllByContratoIdAndMarcaTemporal(Long contratoId, Byte marcaTemporal);
    List<ContratoPeriodoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<ContratoPeriodoEntity> findByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes);
    Optional<ContratoPeriodoEntity> findByContratoPeriodoId(Long contratoPeriodoId);
    void deleteByContratoPeriodoId(Long contratoPeriodoId);
}

package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoFacturaEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaContratoFacturaRepository extends JpaRepository<ContratoFacturaEntity, Long> {
    List<ContratoFacturaEntity> findAllByPendienteAndContratoIdIn(Byte pendiente, List<Long> contratoIds);
    List<ContratoFacturaEntity> findAllByExcluidoAndContratoIdIn(Byte excluido, List<Long> contratoIds);
    List<ContratoFacturaEntity> findAllByContratoIdOrderByFechaDesc(Long contratoId);
    List<ContratoFacturaEntity> findAllByPendiente(Byte pendiente);
    List<ContratoFacturaEntity> findAllByAcreditacionAndEnvio(OffsetDateTime fecha, Integer envio);
    Optional<ContratoFacturaEntity> findByContratofacturaId(Long contratofacturaId);
    Optional<ContratoFacturaEntity> findFirstByContratoIdInAndCbuNotOrderByFechaDesc(List<Long> contratoIds,
                                                                                    String cbu);
    void deleteByContratofacturaId(Long contratofacturaId);
}

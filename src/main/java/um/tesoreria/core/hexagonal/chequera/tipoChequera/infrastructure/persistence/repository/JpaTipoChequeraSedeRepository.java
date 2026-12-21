package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSedeEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaTipoChequeraSedeRepository extends JpaRepository<TipoChequeraSedeEntity, Integer> {
    List<TipoChequeraSedeEntity> findAllByGeograficaId(Integer geograficaId);
    List<TipoChequeraSedeEntity> findAllByTipoChequeraIdInAndClaseChequeraIdIn(List<Integer> tipoChequeraIds,
                                                                              List<Integer> claseChequeraIds);
    Optional<TipoChequeraSedeEntity> findByTipoChequeraId(Integer tipoChequeraId);
}

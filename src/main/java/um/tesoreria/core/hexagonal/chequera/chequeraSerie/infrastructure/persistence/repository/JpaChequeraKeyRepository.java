package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraKeyEntity;

import java.util.List;

@Repository
public interface JpaChequeraKeyRepository extends JpaRepository<ChequeraKeyEntity, Long> {
    List<ChequeraKeyEntity> findAllByChequeraKeyInOrderByLectivoIdDesc(List<String> chequeraKeys);
}

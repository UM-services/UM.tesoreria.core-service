package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSearchEntity;

@Repository
public interface JpaTipoChequeraSearchRepository extends JpaRepository<TipoChequeraSearchEntity, Integer>,
        JpaTipoChequeraSearchRepositoryCustom {
}

package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity.ContratoExcluidoEntity;

@Repository
public interface JpaContratoExcluidoRepository extends JpaRepository<ContratoExcluidoEntity, String> {
}

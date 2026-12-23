package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraLectivoSedeEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraLectivoSedeEntityId;

import java.util.List;

@Repository
public interface JpaTipoChequeraLectivoSedeRepository
        extends JpaRepository<TipoChequeraLectivoSedeEntity, TipoChequeraLectivoSedeEntityId> {
    List<TipoChequeraLectivoSedeEntity> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId);
    List<TipoChequeraLectivoSedeEntity> findAllByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId,
                                                                                      Integer lectivoId,
                                                                                      Integer geograficaId);
}

package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraFacultadLectivoGeograficaCantidadEntity;

import java.util.List;

@Repository
public interface JpaTipoChequeraFacultadLectivoGeograficaCantidadRepository
        extends JpaRepository<TipoChequeraFacultadLectivoGeograficaCantidadEntity, String> {

    List<TipoChequeraFacultadLectivoGeograficaCantidadEntity> findAllByFacultadIdAndLectivoIdAndGeograficaId(
            int facultadId, int lectivoId, int geograficaId);

}

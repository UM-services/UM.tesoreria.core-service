package um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceChequera;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock;

import java.util.List;
import java.util.Optional;

public interface AlcanceLockRepository {

    /** Inserta el bloqueo; una violación de unicidad indica que el alcance ya está ocupado. */
    AlcanceLock crear(AlcanceLock lock);

    Optional<AlcanceLock> findByAlcance(AlcanceChequera alcance);

    void eliminar(AlcanceChequera alcance);

    List<AlcanceLock> findAll();
}

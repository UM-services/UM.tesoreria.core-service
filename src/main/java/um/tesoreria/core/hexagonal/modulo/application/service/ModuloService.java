package um.tesoreria.core.hexagonal.modulo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.*;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModuloService {

    private final GetAllModuloUseCase getAllUseCase;
    private final GetModuloByIdUseCase getByIdUseCase;
    private final CreateModuloUseCase createUseCase;
    private final UpdateModuloUseCase updateUseCase;
    private final DeleteModuloUseCase deleteUseCase;

    public List<Modulo> findAll() {
        return getAllUseCase.getAllModulo();
    }

    public Optional<Modulo> findById(Integer moduloId) {
        return getByIdUseCase.getModuloById(moduloId);
    }

    public Modulo create(Modulo modulo) {
        return createUseCase.createModulo(modulo);
    }

    public Modulo update(Modulo modulo) {
        return updateUseCase.updateModulo(modulo);
    }

    public void delete(Integer moduloId) {
        deleteUseCase.deleteModulo(moduloId);
    }
}

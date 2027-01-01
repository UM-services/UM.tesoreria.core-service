package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in.GetFacultadPagoCuentaByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.out.FacultadPagoCuentaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetFacultadPagoCuentaByUniqueUseCaseImpl implements GetFacultadPagoCuentaByUniqueUseCase {

    private final FacultadPagoCuentaRepository repository;

    @Override
    public Optional<FacultadPagoCuenta> getByUnique(Integer facultadId, Integer tipoPagoId) {
        return repository.findByFacultadIdAndTipoPagoId(facultadId, tipoPagoId);
    }
}

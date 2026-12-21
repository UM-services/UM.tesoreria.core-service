package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.exception.FacultadPagoCuentaException;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in.GetFacultadPagoCuentaByUniqueUseCase;

@Service
@RequiredArgsConstructor
public class FacultadPagoCuentaService {

    private final GetFacultadPagoCuentaByUniqueUseCase getFacultadPagoCuentaByUniqueUseCase;

    public FacultadPagoCuenta findByUnique(Integer facultadId, Integer tipoPagoId) {
        return getFacultadPagoCuentaByUniqueUseCase.getByUnique(facultadId, tipoPagoId)
                .orElseThrow(() -> new FacultadPagoCuentaException(facultadId, tipoPagoId));
    }
}

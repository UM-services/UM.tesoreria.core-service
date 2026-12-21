package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in;

import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;

import java.util.Optional;

public interface GetFacultadPagoCuentaByUniqueUseCase {

    Optional<FacultadPagoCuenta> getByUnique(Integer facultadId, Integer tipoPagoId);
}

package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.out;

import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;

import java.util.Optional;

public interface FacultadPagoCuentaRepository {

    Optional<FacultadPagoCuenta> findByFacultadIdAndTipoPagoId(Integer facultadId, Integer tipoPagoId);
}

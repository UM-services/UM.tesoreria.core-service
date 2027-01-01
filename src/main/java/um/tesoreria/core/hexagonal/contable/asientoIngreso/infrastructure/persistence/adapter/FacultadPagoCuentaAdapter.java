package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.FacultadPagoCuentaPort;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in.GetFacultadPagoCuentaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FacultadPagoCuentaAdapter implements FacultadPagoCuentaPort {

    private final GetFacultadPagoCuentaByUniqueUseCase getFacultadPagoCuentaByUniqueUseCase;

    @Override
    public Optional<BigDecimal> findCuentaByFacultadIdAndTipoPagoId(Integer facultadId, Integer tipoPagoId) {
        return getFacultadPagoCuentaByUniqueUseCase.getByUnique(facultadId, tipoPagoId)
                .map(facultadPagoCuenta -> facultadPagoCuenta.getCuenta());
    }
}

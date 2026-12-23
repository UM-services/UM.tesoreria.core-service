package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.out.FacultadPagoCuentaRepository;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.mapper.FacultadPagoCuentaMapper;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.repository.JpaFacultadPagoCuentaRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaFacultadPagoCuentaRepositoryAdapter implements FacultadPagoCuentaRepository {

    private final JpaFacultadPagoCuentaRepository jpaRepository;
    private final FacultadPagoCuentaMapper mapper;

    @Override
    public Optional<FacultadPagoCuenta> findByFacultadIdAndTipoPagoId(Integer facultadId, Integer tipoPagoId) {
        return jpaRepository.findByFacultadIdAndTipoPagoId(facultadId, tipoPagoId).map(mapper::toDomain);
    }
}

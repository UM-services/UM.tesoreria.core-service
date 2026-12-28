package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaCuenta;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaFacultad;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.DependenciaGeografica;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.ports.out.DependenciaRepository;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.entity.DependenciaEntity;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.mapper.DependenciaMapper;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.repository.JpaDependenciaRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaDependenciaRepositoryAdapter implements DependenciaRepository {
    private final JpaDependenciaRepository repository;
    private final DependenciaMapper mapper;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;

    @Override
    public List<Dependencia> findAll() {
        return repository.findAllByOrderByNombre().stream()
                .map(mapper::toDomain)
                .map(this::enrich)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Dependencia> findById(Integer dependenciaId) {
        return repository.findByDependenciaId(dependenciaId)
                .map(mapper::toDomain)
                .map(this::enrich);
    }

    @Override
    public Dependencia save(Dependencia domain) {
        DependenciaEntity entity = mapper.toEntity(domain);
        return mapper.toDomain(repository.save(entity));
    }

    private Dependencia enrich(Dependencia domain) {
        if (domain == null) {
            return null;
        }
        if (domain.getFacultadId() != null) {
            getFacultadByIdUseCase.getById(domain.getFacultadId()).ifPresent(facultad ->
                    domain.setFacultad(DependenciaFacultad.builder()
                            .facultadId(facultad.getFacultadId())
                            .nombre(facultad.getNombre())
                            .codigoempresa(facultad.getCodigoempresa())
                            .server(facultad.getServer())
                            .dbadm(facultad.getDbadm())
                            .dsn(facultad.getDsn())
                            .cuentacontable(facultad.getCuentacontable())
                            .apiserver(facultad.getApiserver())
                            .apiport(facultad.getApiport())
                            .guaraniResponsableAcademica(facultad.getGuaraniResponsableAcademica())
                            .created(facultad.createdAudit())
                            .updated(facultad.updatedAudit())
                            .build()));
        }
        if (domain.getGeograficaId() != null) {
            getGeograficaByIdUseCase.getGeograficaById(domain.getGeograficaId()).ifPresent(geografica ->
                    domain.setGeografica(DependenciaGeografica.builder()
                            .geograficaId(geografica.getGeograficaId())
                            .nombre(geografica.getNombre())
                            .sinChequera(geografica.getSinChequera())
                            .build()));
        }
        if (domain.getCuentaHonorariosPagar() != null) {
            getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(domain.getCuentaHonorariosPagar())
                    .ifPresent(cuenta -> domain.setCuenta(DependenciaCuenta.builder()
                            .numeroCuenta(cuenta.getNumeroCuenta())
                            .nombre(cuenta.getNombre())
                            .integradora(cuenta.getIntegradora())
                            .grado(cuenta.getGrado())
                            .grado1(cuenta.getGrado1())
                            .grado2(cuenta.getGrado2())
                            .grado3(cuenta.getGrado3())
                            .grado4(cuenta.getGrado4())
                            .geograficaId(cuenta.getGeograficaId())
                            .fechaBloqueo(cuenta.getFechaBloqueo())
                            .visible(cuenta.getVisible())
                            .cuentaContableId(cuenta.getCuentaContableId())
                            .created(cuenta.getCreated())
                            .updated(cuenta.getUpdated())
                            .build()));
        }
        return domain;
    }
}

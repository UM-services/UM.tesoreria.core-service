package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.ClaseChequeraImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.CuentaImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.FacultadImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.GeograficaImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoTotalImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.ProductoImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.TipoChequeraImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.ports.out.LectivoTotalImputacionRepository;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.entity.LectivoTotalImputacionEntity;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.mapper.LectivoTotalImputacionMapper;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.repository.JpaLectivoTotalImputacionRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaLectivoTotalImputacionRepositoryAdapter implements LectivoTotalImputacionRepository {

    private final JpaLectivoTotalImputacionRepository jpaLectivoTotalImputacionRepository;
    private final LectivoTotalImputacionMapper mapper;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetProductoByIdUseCase getProductoByIdUseCase;
    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;

    @Override
    public List<LectivoTotalImputacion> findAllByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        Referencias referencias = new Referencias();
        return jpaLectivoTotalImputacionRepository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId)
                .stream().map(entity -> toDomainConReferencias(entity, referencias)).collect(Collectors.toList());
    }

    @Override
    public List<LectivoTotalImputacion> findAllByLectivo(Integer lectivoId) {
        Referencias referencias = new Referencias();
        return jpaLectivoTotalImputacionRepository.findAllByLectivoId(lectivoId)
                .stream().map(entity -> toDomainConReferencias(entity, referencias)).collect(Collectors.toList());
    }

    @Override
    public Optional<LectivoTotalImputacion> findByProducto(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId) {
        Referencias referencias = new Referencias();
        return jpaLectivoTotalImputacionRepository
                .findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(facultadId, lectivoId, tipoChequeraId, productoId)
                .map(entity -> toDomainConReferencias(entity, referencias));
    }

    @Override
    public LectivoTotalImputacion add(LectivoTotalImputacion lectivoTotalImputacion) {
        LectivoTotalImputacionEntity entity = mapper.toEntity(lectivoTotalImputacion);
        LectivoTotalImputacionEntity saved = jpaLectivoTotalImputacionRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<LectivoTotalImputacion> update(Long id, LectivoTotalImputacion lectivoTotalImputacion) {
        if (jpaLectivoTotalImputacionRepository.existsById(id)) {
            LectivoTotalImputacionEntity entity = mapper.toEntity(lectivoTotalImputacion);
            entity.setLectivoTotalImputacionId(id);
            LectivoTotalImputacionEntity updated = jpaLectivoTotalImputacionRepository.save(entity);
            return Optional.of(mapper.toDomain(updated));
        }
        return Optional.empty();
    }

    @Override
    public Optional<LectivoTotalImputacion> findById(Long id) {
        Referencias referencias = new Referencias();
        return jpaLectivoTotalImputacionRepository.findById(id)
                .map(entity -> toDomainConReferencias(entity, referencias));
    }

    private LectivoTotalImputacion toDomainConReferencias(LectivoTotalImputacionEntity entity, Referencias referencias) {
        LectivoTotalImputacion domain = mapper.toDomain(entity);
        if (domain == null) {
            return null;
        }
        domain.setFacultad(referencias.facultad(domain.getFacultadId()));
        domain.setLectivo(referencias.lectivo(domain.getLectivoId()));
        domain.setTipoChequera(referencias.tipoChequera(domain.getTipoChequeraId()));
        domain.setProducto(referencias.producto(domain.getProductoId()));
        domain.setCuenta(referencias.cuenta(domain.getNumeroCuenta()));
        return domain;
    }

    private final class Referencias {
        private final Map<Integer, Optional<FacultadImputacion>> facultades = new HashMap<>();
        private final Map<Integer, Optional<LectivoImputacion>> lectivos = new HashMap<>();
        private final Map<Integer, Optional<TipoChequeraImputacion>> tipos = new HashMap<>();
        private final Map<Integer, Optional<ProductoImputacion>> productos = new HashMap<>();
        private final Map<BigDecimal, Optional<CuentaImputacion>> cuentas = new HashMap<>();

        FacultadImputacion facultad(Integer id) {
            if (id == null) {
                return null;
            }
            return facultades.computeIfAbsent(id, key -> getFacultadByIdUseCase.getById(key)
                    .map(facultad -> FacultadImputacion.builder()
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
                            .fechaAuditoria(facultad.getFechaAuditoria())
                            .usuarioAuditoria(facultad.getUsuarioAuditoria())
                            .build())).orElse(null);
        }

        LectivoImputacion lectivo(Integer id) {
            if (id == null) {
                return null;
            }
            return lectivos.computeIfAbsent(id, key -> getLectivoByIdUseCase.getLectivoById(key)
                    .map(lectivo -> LectivoImputacion.builder()
                            .lectivoId(lectivo.getLectivoId())
                            .nombre(lectivo.getNombre())
                            .fechaInicio(lectivo.getFechaInicio())
                            .fechaFinal(lectivo.getFechaFinal())
                            .build())).orElse(null);
        }

        TipoChequeraImputacion tipoChequera(Integer id) {
            if (id == null) {
                return null;
            }
            return tipos.computeIfAbsent(id, key -> getTipoChequeraByIdUseCase.getTipoChequeraById(key)
                    .map(tipo -> TipoChequeraImputacion.builder()
                            .tipoChequeraId(tipo.getTipoChequeraId())
                            .nombre(tipo.getNombre())
                            .prefijo(tipo.getPrefijo())
                            .geograficaId(tipo.getGeograficaId())
                            .claseChequeraId(tipo.getClaseChequeraId())
                            .imprimir(tipo.getImprimir())
                            .contado(tipo.getContado())
                            .multiple(tipo.getMultiple())
                            .emailCopia(tipo.getEmailCopia())
                            .geografica(tipo.getGeografica() == null ? null : GeograficaImputacion.builder()
                                    .geograficaId(tipo.getGeografica().getGeograficaId())
                                    .nombre(tipo.getGeografica().getNombre())
                                    .sinChequera(tipo.getGeografica().getSinChequera())
                                    .build())
                            .claseChequera(tipo.getClaseChequera() == null ? null : ClaseChequeraImputacion.builder()
                                    .claseChequeraId(tipo.getClaseChequera().getClaseChequeraId())
                                    .nombre(tipo.getClaseChequera().getNombre())
                                    .preuniversitario(tipo.getClaseChequera().getPreuniversitario())
                                    .grado(tipo.getClaseChequera().getGrado())
                                    .posgrado(tipo.getClaseChequera().getPosgrado())
                                    .curso(tipo.getClaseChequera().getCurso())
                                    .secundario(tipo.getClaseChequera().getSecundario())
                                    .titulo(tipo.getClaseChequera().getTitulo())
                                    .tramite(tipo.getClaseChequera().getTramite())
                                    .build())
                            .build())).orElse(null);
        }

        ProductoImputacion producto(Integer id) {
            if (id == null) {
                return null;
            }
            return productos.computeIfAbsent(id, key -> getProductoByIdUseCase.getProductoById(key)
                    .map(producto -> ProductoImputacion.builder()
                            .productoId(producto.getProductoId())
                            .nombre(producto.getNombre())
                            .build())).orElse(null);
        }

        CuentaImputacion cuenta(BigDecimal numeroCuenta) {
            if (numeroCuenta == null) {
                return null;
            }
            BigDecimal clave = numeroCuenta.stripTrailingZeros();
            return cuentas.computeIfAbsent(clave, key -> getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta)
                    .map(cuenta -> CuentaImputacion.builder()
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
                            .build())).orElse(null);
        }
    }

    @Override
    public List<LectivoTotalImputacion> findAllByFacultadIdIn(Collection<Integer> facultadIds) {
        return jpaLectivoTotalImputacionRepository.findAllByFacultadIdIn(facultadIds).stream()
                .map(mapper::toDomain)
                .toList();
    }
}

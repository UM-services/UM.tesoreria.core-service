package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoTotalImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.entity.LectivoTotalImputacionEntity;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.mapper.LectivoTotalImputacionMapper;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.infrastructure.persistence.repository.JpaLectivoTotalImputacionRepository;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.Producto;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraGeografica;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaLectivoTotalImputacionRepositoryAdapter.class, JpaLectivoTotalImputacionRepositoryAdapterTest.TestAuditingConfig.class})
class JpaLectivoTotalImputacionRepositoryAdapterTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {}

    @Autowired
    private JpaLectivoTotalImputacionRepositoryAdapter adapter;

    @Autowired
    private JpaLectivoTotalImputacionRepository jpaRepository;

    @MockitoBean
    private LectivoTotalImputacionMapper mapper;
    @MockitoBean
    private GetFacultadByIdUseCase getFacultadByIdUseCase;
    @MockitoBean
    private GetLectivoByIdUseCase getLectivoByIdUseCase;
    @MockitoBean
    private GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    @MockitoBean
    private GetProductoByIdUseCase getProductoByIdUseCase;
    @MockitoBean
    private GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;

    @Test
    void add_savesAndMaps() {
        var domain = LectivoTotalImputacion.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();

        var entityWithoutId = LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();

        var expectedDomain = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(1L)
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();

        when(mapper.toEntity(domain)).thenReturn(entityWithoutId);
        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class))).thenReturn(expectedDomain);

        var result = adapter.add(domain);

        assertThat(result).isEqualTo(expectedDomain);
        verify(mapper).toEntity(domain);
        verify(mapper).toDomain(any(LectivoTotalImputacionEntity.class));
    }

    @Test
    void findById_whenFound_mapsAndReturns() {
        var saved = jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build());

        var expected = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(saved.getLectivoTotalImputacionId())
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();

        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class))).thenReturn(expected);

        Optional<LectivoTotalImputacion> result = adapter.findById(saved.getLectivoTotalImputacionId());

        assertThat(result).contains(expected);
    }

    @Test
    void findById_whenNotFound_returnsEmpty() {
        var result = adapter.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    void findAllByTipo_returnsMappedList() {
        jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("10.00")).build());
        jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(5)
                .numeroCuenta(new BigDecimal("20.00")).build());

        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class)))
                .thenReturn(LectivoTotalImputacion.builder().build())
                .thenReturn(LectivoTotalImputacion.builder().build());

        var results = adapter.findAllByTipo(1, 2, 3);

        assertThat(results).hasSize(2);
    }

    @Test
    void findAllByLectivo_returnsMappedList() {
        jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("10.00")).build());

        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class)))
                .thenReturn(LectivoTotalImputacion.builder().build());

        var results = adapter.findAllByLectivo(2);

        assertThat(results).hasSize(1);
    }

    @Test
    void findByProducto_whenFound_mapsAndReturns() {
        jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("10.00")).build());

        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class)))
                .thenReturn(LectivoTotalImputacion.builder().lectivoTotalImputacionId(1L).build());

        var result = adapter.findByProducto(1, 2, 3, 4);

        assertThat(result).isPresent();
    }

    @Test
    void findByProducto_whenNotFound_returnsEmpty() {
        var result = adapter.findByProducto(1, 2, 3, 999);

        assertThat(result).isEmpty();
    }

    @Test
    void update_whenFound_updatesAndMaps() {
        var saved = jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("10.00")).build());
        jpaRepository.flush();
        var id = saved.getLectivoTotalImputacionId();

        var updateDomain = LectivoTotalImputacion.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("99.99")).build();

        var updateEntity = LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("99.99")).build();

        when(mapper.toEntity(updateDomain)).thenReturn(updateEntity);
        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class)))
                .thenReturn(LectivoTotalImputacion.builder().lectivoTotalImputacionId(id).build());

        var result = adapter.update(id, updateDomain);

        assertThat(result).isPresent();
    }

    @Test
    void update_whenNotFound_returnsEmpty() {
        var domain = LectivoTotalImputacion.builder().build();

        var result = adapter.update(999L, domain);

        assertThat(result).isEmpty();
    }


    @Test
    void findById_enriqueceReferenciasPorPuertosPublicos() {
        var saved = jpaRepository.save(LectivoTotalImputacionEntity.builder()
                .facultadId(2).lectivoId(32).tipoChequeraId(608).productoId(2)
                .numeroCuenta(new BigDecimal("30101030002")).build());
        var scalar = LectivoTotalImputacion.builder()
                .lectivoTotalImputacionId(saved.getLectivoTotalImputacionId())
                .facultadId(2).lectivoId(32).tipoChequeraId(608).productoId(2)
                .numeroCuenta(new BigDecimal("30101030002")).build();
        var fechaInicio = OffsetDateTime.of(2021, 3, 15, 0, 0, 0, 0, ZoneOffset.UTC);
        var fechaFinal = OffsetDateTime.of(2022, 3, 14, 0, 0, 0, 0, ZoneOffset.UTC);
        var created = LocalDateTime.of(2026, 10, 30, 15, 18, 38);
        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class))).thenReturn(scalar);
        when(getFacultadByIdUseCase.getById(2)).thenReturn(Optional.of(Facultad.builder()
                .facultadId(2).nombre("Facultad").codigoempresa("79035").server("192.168.1.3")
                .dbadm("fauadm").dsn("fau").cuentacontable(new BigDecimal("101020303"))
                .apiserver("192.168.1.127").apiport(8102L).guaraniResponsableAcademica(5).build()));
        when(getLectivoByIdUseCase.getLectivoById(32)).thenReturn(Optional.of(Lectivo.builder()
                .lectivoId(32).nombre("Lectivo 2021 - 2022").fechaInicio(fechaInicio)
                .fechaFinal(fechaFinal).build()));
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(608)).thenReturn(Optional.of(TipoChequera.builder()
                .tipoChequeraId(608).nombre("Matrícula").prefijo("$").geograficaId(1).claseChequeraId(2)
                .imprimir((byte) 0).contado((byte) 0).multiple((byte) 0)
                .geografica(new TipoChequeraGeografica(1, "Mendoza", (byte) 0))
                .claseChequera(TipoChequeraClase.builder().claseChequeraId(2).nombre("Grado")
                        .preuniversitario((byte) 0).grado((byte) 1).posgrado((byte) 0)
                        .curso((byte) 0).secundario((byte) 0).titulo((byte) 0).tramite((byte) 0).build())
                .build()));
        when(getProductoByIdUseCase.getProductoById(2)).thenReturn(Optional.of(Producto.builder()
                .productoId(2).nombre("Matrícula").build()));
        when(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(new BigDecimal("30101030002")))
                .thenReturn(Optional.of(Cuenta.builder().numeroCuenta(new BigDecimal("30101030002"))
                        .nombre("Matriculas FAU SC").integradora((byte) 0).grado(5)
                        .grado1(new BigDecimal("30000000000")).grado2(new BigDecimal("30100000000"))
                        .grado3(new BigDecimal("30101000000")).grado4(new BigDecimal("30101030000"))
                        .visible((byte) 1).cuentaContableId(664L).created(created).build()));

        var result = adapter.findById(saved.getLectivoTotalImputacionId()).orElseThrow();

        assertThat(result.getFacultad().getNombre()).isEqualTo("Facultad");
        assertThat(result.getFacultad().getApiport()).isEqualTo(8102L);
        assertThat(result.getLectivo().getNombre()).isEqualTo("Lectivo 2021 - 2022");
        assertThat(result.getTipoChequera().getGeografica().getNombre()).isEqualTo("Mendoza");
        assertThat(result.getTipoChequera().getClaseChequera().getNombre()).isEqualTo("Grado");
        assertThat(result.getProducto().getNombre()).isEqualTo("Matrícula");
        assertThat(result.getCuenta().getNombre()).isEqualTo("Matriculas FAU SC");
        assertThat(result.getCuenta().getCreated()).isEqualTo(created);
    }

    @Test
    void addYUpdateNoEnriquecenComoAntes() {
        var domain = LectivoTotalImputacion.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();
        var entity = LectivoTotalImputacionEntity.builder()
                .facultadId(1).lectivoId(2).tipoChequeraId(3).productoId(4)
                .numeroCuenta(new BigDecimal("100.50")).build();
        var expected = LectivoTotalImputacion.builder().lectivoTotalImputacionId(1L).build();
        when(mapper.toEntity(domain)).thenReturn(entity);
        when(mapper.toDomain(any(LectivoTotalImputacionEntity.class))).thenReturn(expected);

        var added = adapter.add(domain);

        assertThat(added.getFacultad()).isNull();
        assertThat(added.getCuenta()).isNull();
        verifyNoInteractions(getFacultadByIdUseCase, getLectivoByIdUseCase, getTipoChequeraByIdUseCase,
                getProductoByIdUseCase, getCuentaByNumeroCuentaUseCase);
    }
}

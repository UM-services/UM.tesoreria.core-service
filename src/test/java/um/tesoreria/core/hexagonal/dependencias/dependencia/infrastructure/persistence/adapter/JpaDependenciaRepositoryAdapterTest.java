package um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.model.Dependencia;
import um.tesoreria.core.hexagonal.dependencias.dependencia.domain.ports.out.DependenciaRepository;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.entity.DependenciaEntity;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.mapper.DependenciaMapper;
import um.tesoreria.core.hexagonal.dependencias.dependencia.infrastructure.persistence.repository.JpaDependenciaRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaDependenciaRepositoryAdapterTest {

    @Mock JpaDependenciaRepository repository;
    @Mock GetFacultadByIdUseCase getFacultad;
    @Mock GetGeograficaByIdUseCase getGeografica;
    @Mock GetCuentaByNumeroCuentaUseCase getCuenta;
    private final DependenciaMapper mapper = new DependenciaMapper();

    @Test
    void findByIdEnriqueceFacultadGeograficaYCuenta() {
        DependenciaEntity entity = DependenciaEntity.builder()
                .dependenciaId(30).nombre("FAU").acronimo("FAU")
                .facultadId(6).geograficaId(1)
                .cuentaHonorariosPagar(new BigDecimal("40101030031"))
                .build();
        when(repository.findByDependenciaId(30)).thenReturn(Optional.of(entity));
        when(getFacultad.getById(6)).thenReturn(Optional.of(Facultad.builder()
                .facultadId(6).nombre("Rectorado").cuentacontable(new BigDecimal("101020301"))
                .apiserver("192.168.1.127").apiport(8106L).guaraniResponsableAcademica(4).build()));
        when(getGeografica.getGeograficaById(1)).thenReturn(Optional.of(
                new Geografica(1, "Mendoza", (byte) 0)));
        when(getCuenta.getCuentaByNumeroCuenta(new BigDecimal("40101030031")))
                .thenReturn(Optional.of(Cuenta.builder()
                        .numeroCuenta(new BigDecimal("40101030031"))
                        .nombre("Honorarios Docentes contratados FAU")
                        .integradora((byte) 0).grado(5)
                        .grado1(new BigDecimal("40000000000")).grado2(new BigDecimal("40100000000"))
                        .grado3(new BigDecimal("40101000000")).grado4(new BigDecimal("40101030000"))
                        .visible((byte) 1).cuentaContableId(840L)
                        .fechaBloqueo(OffsetDateTime.parse("2026-10-30T15:18:38Z"))
                        .updated(LocalDateTime.of(2026, 10, 30, 15, 18, 38))
                        .build()));

        var adapter = new JpaDependenciaRepositoryAdapter(repository, mapper, getFacultad, getGeografica, getCuenta);
        Dependencia dependencia = adapter.findById(30).orElseThrow();

        assertThat(dependencia.getFacultad().getNombre()).isEqualTo("Rectorado");
        assertThat(dependencia.getFacultad().getApiport()).isEqualTo(8106L);
        assertThat(dependencia.getGeografica().getNombre()).isEqualTo("Mendoza");
        assertThat(dependencia.getCuenta().getNumeroCuenta()).isEqualByComparingTo("40101030031");
        assertThat(dependencia.getCuenta().getNombre()).isEqualTo("Honorarios Docentes contratados FAU");
        assertThat(dependencia.getCuenta().getVisible()).isEqualTo((byte) 1);
    }

    @Test
    void findAllEnriqueceYOrdenaElRepositorio() {
        when(repository.findAllByOrderByNombre()).thenReturn(List.of(DependenciaEntity.builder()
                .dependenciaId(12).nombre("Biblioteca").acronimo("BIBL")
                .facultadId(6).geograficaId(1).build()));
        when(getFacultad.getById(6)).thenReturn(Optional.of(Facultad.builder().facultadId(6).nombre("Rectorado").build()));
        when(getGeografica.getGeograficaById(1)).thenReturn(Optional.empty());

        var adapter = new JpaDependenciaRepositoryAdapter(repository, mapper, getFacultad, getGeografica, getCuenta);
        List<Dependencia> resultado = adapter.findAll();

        assertThat(resultado).singleElement().satisfies(d -> {
            assertThat(d.getDependenciaId()).isEqualTo(12);
            assertThat(d.getFacultad().getNombre()).isEqualTo("Rectorado");
            assertThat(d.getGeografica()).isNull();
            assertThat(d.getCuenta()).isNull();
        });
        verify(getCuenta, org.mockito.Mockito.never()).getCuentaByNumeroCuenta(org.mockito.ArgumentMatchers.any());
    }
}

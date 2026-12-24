package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoFacultadResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoGeograficaResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaResumen;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetAllContratadoPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.GetContratoByIdUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CatalogoHaberesPort;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRequest;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper.CursoCargoContratadoDtoMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CursoCargoContratadoDtoMapperTest {

    private final CatalogoHaberesPort catalogo = mock(CatalogoHaberesPort.class);
    private final GetContratoByIdUseCase contratoById = mock(GetContratoByIdUseCase.class);
    private final GetAllContratadoPersonaUseCase contratadoPersona =
            mock(GetAllContratadoPersonaUseCase.class);
    private final CursoCargoContratadoDtoMapper mapper = new CursoCargoContratadoDtoMapper(
            catalogo, contratoById, contratadoPersona);

    @Test
    void mapeaContratoConSusResumenesLocales() {
        when(catalogo.findByCursoId(2101L)).thenReturn(CursoHaberes.builder().cursoId(2101L).nombre("Curso").build());
        when(catalogo.findByCargoTipoId(1)).thenReturn(CargoTipo.builder().cargoTipoId(1).nombre("Titular").build());
        when(contratoById.getContratoById(5323L)).thenReturn(Optional.of(Contrato.builder()
                .contratoId(5323L).personaId(new BigDecimal("38209918")).documentoId(1)
                .facultadId(4).geograficaId(2).cargo("").montoFijo(new BigDecimal("5268.00"))
                .desde(OffsetDateTime.parse("2021-04-01T00:00:00Z")).ajuste((byte) 1)
                .persona(new ContratoPersonaResumen(new BigDecimal("38209918"), "ALONSO AREVALO", "Maria Agustina",
                        "23-38209918-4"))
                .facultad(new ContratoFacultadResumen("Facultad de Ciencias de la Salud"))
                .geografica(new ContratoGeograficaResumen("San Rafael"))
                .build()));
        CursoCargoContratado cargo = CursoCargoContratado.builder()
                .cursoCargoContratadoId(10L).cursoId(2101L).anho(2021).mes(5).contratoId(5323L)
                .cargoTipoId(1).horasSemanales(new BigDecimal("6.0")).acreditado((byte) 0).build();

        var response = mapper.toResponse(cargo);

        assertThat(response.getCurso().getCursoId()).isEqualTo(2101L);
        assertThat(response.getCargoTipo().getNombre()).isEqualTo("Titular");
        assertThat(response.getContrato().getContratoId()).isEqualTo(5323L);
        assertThat(response.getContrato().getPersona().getApellidoNombre())
                .isEqualTo("ALONSO AREVALO, Maria Agustina");
        assertThat(response.getContrato().getFacultad().getNombre()).isEqualTo("Facultad de Ciencias de la Salud");
        assertThat(response.getContrato().getGeografica().getNombre()).isEqualTo("San Rafael");
    }

    @Test
    void elRegistroEnriqueceLaPersonaContratadaPorPuertoPublico() {
        when(contratadoPersona.findByPersonaIdAndDocumentoId(new BigDecimal("38209918"), 1))
                .thenReturn(Optional.of(ContratadoPersona.builder()
                        .uniqueId("38209918.1").personaId(new BigDecimal("38209918")).documentoId(1)
                        .apellido("ALONSO AREVALO").nombre("Maria Agustina").cuit("23-38209918-4").build()));
        LocalDateTime created = LocalDateTime.parse("2021-04-01T10:00:00");
        LocalDateTime updated = LocalDateTime.parse("2021-05-01T10:00:00");
        CursoCargoContratado cargo = CursoCargoContratado.builder()
                .cursoCargoContratadoId(10L)
                .cursoId(2101L)
                .anho(2021)
                .mes(5)
                .contratoId(5323L)
                .personaId(new BigDecimal("38209918"))
                .documentoId(1)
                .cargoTipoId(1)
                .created(created)
                .updated(updated)
                .build();

        var response = mapper.toRegistroResponse(cargo);

        assertThat(response.getContratadoPersona().getUniqueId()).isEqualTo("38209918.1");
        assertThat(response.getContratadoPersona().getApellido()).isEqualTo("ALONSO AREVALO");
        assertThat(response.getContratadoPersona().getCuit()).isEqualTo("23-38209918-4");
        assertThat(response.getPeriodo()).isEqualTo("2021.5");
        assertThat(response.getCreated()).isEqualTo(created);
        assertThat(response.getUpdated()).isEqualTo(updated);
        assertThat(response.getCargoTipoId()).isEqualTo(1);
    }

    @Test
    void toDomainAplicaLosDefaultsHistoricosDelRequest() {
        CursoCargoContratado cargo = mapper.toDomain(CursoCargoContratadoRequest.builder()
                .cursoCargoContratadoId(10L).cursoId(2101L).contratoId(5323L)
                .personaId(new BigDecimal("38209918")).documentoId(1).cargoTipoId(1).build());

        assertThat(cargo.getCursoCargoContratadoId()).isEqualTo(10L);
        assertThat(cargo.getAnho()).isZero();
        assertThat(cargo.getMes()).isZero();
        assertThat(cargo.getHorasSemanales()).isEqualByComparingTo("0");
        assertThat(cargo.getHorasTotales()).isEqualByComparingTo("0");
        assertThat(cargo.getAcreditado()).isZero();
        assertThat(cargo.periodo()).isEqualTo("0.0");
    }

}

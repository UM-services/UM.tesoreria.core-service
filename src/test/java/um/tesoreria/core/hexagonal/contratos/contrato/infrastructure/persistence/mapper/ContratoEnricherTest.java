package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.Contrato;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratoEnricherTest {

    @Mock
    private GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock
    private GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    @Mock
    private GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;

    @InjectMocks
    private ContratoEnricher enricher;

    @Test
    void enriqueceLoteYCacheaPorClave() {
        when(getFacultadByIdUseCase.getById(4))
                .thenReturn(Optional.of(Facultad.builder().facultadId(4).nombre("Salud").build()));
        when(getGeograficaByIdUseCase.getGeograficaById(2))
                .thenReturn(Optional.of(new Geografica(2, "San Rafael", (byte) 0)));
        when(getPersonaByUniqueUseCase.findOptionalByUnique(new BigDecimal("38209918"), 1))
                .thenReturn(Optional.of(Persona.builder().personaId(new BigDecimal("38209918")).documentoId(1)
                        .apellido("ALONSO").nombre("Maria").cuit("23-38209918-4").build()));

        Contrato primero = Contrato.builder().contratoId(1L).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).build();
        Contrato segundo = Contrato.builder().contratoId(2L).facultadId(4).geograficaId(2)
                .personaId(new BigDecimal("38209918")).documentoId(1).build();

        List<Contrato> resultado = enricher.enrich(List.of(primero, segundo));

        assertThat(resultado).hasSize(2);
        assertThat(resultado).allSatisfy(contrato -> {
            assertThat(contrato.getFacultad().getNombre()).isEqualTo("Salud");
            assertThat(contrato.getGeografica().getNombre()).isEqualTo("San Rafael");
            assertThat(contrato.getPersona().getApellidoNombre()).isEqualTo("ALONSO, Maria");
            assertThat(contrato.getPersona().getCuit()).isEqualTo("23-38209918-4");
        });
        verify(getFacultadByIdUseCase).getById(4);
        verify(getGeograficaByIdUseCase).getGeograficaById(2);
        verify(getPersonaByUniqueUseCase).findOptionalByUnique(new BigDecimal("38209918"), 1);
    }

    @Test
    void dejaNulosCuandoNoEncuentraDatosOElContratoEsNulo() {
        when(getFacultadByIdUseCase.getById(9)).thenReturn(Optional.empty());
        when(getGeograficaByIdUseCase.getGeograficaById(8)).thenReturn(Optional.empty());
        when(getPersonaByUniqueUseCase.findOptionalByUnique(new BigDecimal("77"), 2))
                .thenReturn(Optional.empty());

        Contrato contrato = Contrato.builder().facultadId(9).geograficaId(8)
                .personaId(new BigDecimal("77")).documentoId(2).build();

        Contrato resultado = enricher.enrich(contrato);

        assertThat(resultado.getFacultad()).isNull();
        assertThat(resultado.getGeografica()).isNull();
        assertThat(resultado.getPersona()).isNull();
        assertThat(enricher.enrich((Contrato) null)).isNull();
        assertThat(enricher.enrich(List.of())).isEmpty();
        assertThat(enricher.enrich((List<Contrato>) null)).isEmpty();
    }
}

package um.tesoreria.core.hexagonal.contratos.contrato.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratadoPersonaRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetAllContratadoPersonaUseCaseImplTest {

    @Test
    void delegatesFindAll() {
        ContratadoPersonaRepository repository = mock(ContratadoPersonaRepository.class);
        List<ContratadoPersona> expected = List.of(ContratadoPersona.builder().uniqueId("1").apellido("Pérez").build());
        when(repository.findAll()).thenReturn(expected);

        assertThat(new GetAllContratadoPersonaUseCaseImpl(repository).getAllContratadoPersona()).isSameAs(expected);
    }
}

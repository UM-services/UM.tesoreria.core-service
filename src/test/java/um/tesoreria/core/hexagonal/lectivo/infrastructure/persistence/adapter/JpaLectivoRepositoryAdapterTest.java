package um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieLectivoIdsByPersonaUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.entity.LectivoEntity;
import um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.mapper.LectivoMapper;
import um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.repository.JpaLectivoRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaLectivoRepositoryAdapterTest {

    @Mock
    private JpaLectivoRepository jpaLectivoRepository;
    @Mock
    private GetChequeraSerieLectivoIdsByPersonaUseCase getChequeraSerieLectivoIdsByPersonaUseCase;

    private JpaLectivoRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JpaLectivoRepositoryAdapter(jpaLectivoRepository,
                getChequeraSerieLectivoIdsByPersonaUseCase, new LectivoMapper());
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllByPersonaUsaElPuertoDeLectivoIdsYConservaElOrden() {
        var personaId = new BigDecimal("31432494");
        when(getChequeraSerieLectivoIdsByPersonaUseCase.findAllLectivoIdsByPersona(personaId, 1))
                .thenReturn(List.of(14, 12));
        when(jpaLectivoRepository.findAllByLectivoIdIn(any(), any()))
                .thenReturn(List.of(
                        LectivoEntity.builder().lectivoId(14).nombre("Lectivo 14").build(),
                        LectivoEntity.builder().lectivoId(12).nombre("Lectivo 12").build()));

        var lectivos = adapter.findAllByPersona(personaId, 1);

        ArgumentCaptor<List<Integer>> ids = ArgumentCaptor.forClass(List.class);
        verify(jpaLectivoRepository).findAllByLectivoIdIn(ids.capture(),
                eq(Sort.by("lectivoId").descending()));
        assertThat(ids.getValue()).containsExactly(14, 12);
        assertThat(lectivos).extracting(Lectivo::getLectivoId).containsExactly(14, 12);
    }

}

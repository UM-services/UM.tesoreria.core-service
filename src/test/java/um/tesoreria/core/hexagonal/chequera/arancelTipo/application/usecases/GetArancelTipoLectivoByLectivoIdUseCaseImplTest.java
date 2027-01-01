package um.tesoreria.core.hexagonal.chequera.arancelTipo.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipoLectivo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.out.ArancelTipoLectivoRepository;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto.ArancelTipoLectivoResponse;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.mapper.ArancelTipoDtoMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetArancelTipoLectivoByLectivoIdUseCaseImplTest {

    @Mock
    private ArancelTipoLectivoRepository repository;

    @Test
    void consultaElLectivoActualYElAnteriorYConservaLaRespuesta() {
        var useCase = new GetArancelTipoLectivoByLectivoIdUseCaseImpl(repository);
        var actualizado = LocalDateTime.of(2026, 3, 2, 17, 18, 33);
        var esperado = ArancelTipoLectivo.builder()
                .unified("1.37").arancelTipoId(1).descripcion("Ciclo Completo")
                .lectivoId(37).updated(actualizado).build();
        when(repository.findAllByLectivoIdIn(List.of(37, 36))).thenReturn(List.of(esperado));

        var resultado = useCase.findAllByLectivoId(37);

        assertThat(resultado).containsExactly(esperado);
        ArancelTipoLectivoResponse response = new ArancelTipoDtoMapper().toResponse(resultado.getFirst());
        assertThat(response.getUnified()).isEqualTo("1.37");
        assertThat(response.getDescripcion()).isEqualTo("Ciclo Completo");
        assertThat(response.getUpdated()).isEqualTo(actualizado);
        assertThat(response.getCreated()).isNull();
    }

}

package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivo;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadLectivoSede;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.FacultadPersona;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadLectivoSedeRepository;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.out.FacultadPersonaRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FacultadViewUseCasesTest {

    private final FacultadLectivoRepository lectivoRepository = mock(FacultadLectivoRepository.class);
    private final FacultadLectivoSedeRepository sedeRepository = mock(FacultadLectivoSedeRepository.class);
    private final FacultadPersonaRepository personaRepository = mock(FacultadPersonaRepository.class);

    @Test
    void lectivosUsanElConjuntoFijoDeFacultadesHabilitadas() {
        FacultadLectivo expected = FacultadLectivo.builder().unified("1.2").facultadId(1).lectivoId(2).build();
        List<Integer> facultades = List.of(1, 2, 3, 4, 5, 6, 14, 15);
        when(lectivoRepository.findAllByLectivoIdAndFacultadIdIn(2, facultades)).thenReturn(List.of(expected));

        var result = new GetFacultadLectivosByLectivoUseCaseImpl(lectivoRepository).getByLectivoId(2);

        assertThat(result).containsExactly(expected);
        verify(lectivoRepository).findAllByLectivoIdAndFacultadIdIn(2, facultades);
    }

    @Test
    void disenhoConGeograficaCeroListaTodasLasSedesYConSedeFiltra() {
        FacultadLectivoSede expected = FacultadLectivoSede.builder()
                .facultadId(1).lectivoId(2).geograficaId(3).build();
        when(sedeRepository.findAllByLectivoId(2)).thenReturn(List.of(expected));
        when(sedeRepository.findAllByLectivoIdAndGeograficaId(2, 3)).thenReturn(List.of(expected));
        var useCase = new GetFacultadLectivoSedesByDisenhoUseCaseImpl(sedeRepository);

        assertThat(useCase.getByDisenho(2, 0)).containsExactly(expected);
        assertThat(useCase.getByDisenho(2, 3)).containsExactly(expected);
        verify(sedeRepository).findAllByLectivoId(2);
        verify(sedeRepository).findAllByLectivoIdAndGeograficaId(2, 3);
    }

    @Test
    void personasDeleganEnElRepositorio() {
        FacultadPersona expected = FacultadPersona.builder()
                .chequeraId(9L).personaId(new BigDecimal("1")).documentoId(1).lectivoId(2).build();
        when(personaRepository.findAllByPersonaIdAndDocumentoIdAndLectivoId(new BigDecimal("1"), 1, 2))
                .thenReturn(List.of(expected));

        var result = new GetFacultadPersonasByPersonaUseCaseImpl(personaRepository)
                .getByPersona(new BigDecimal("1"), 1, 2);

        assertThat(result).containsExactly(expected);
    }
}

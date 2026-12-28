package um.tesoreria.core.hexagonal.notificacion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.notificacion.domain.model.NotificacionExamen;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.out.NotificacionExamenRepository;

class NotificacionExamenServiceTest {

    @Test
    void delegaElListadoPorFacultadEnElRepositorio() {
        NotificacionExamenRepository repository = mock(NotificacionExamenRepository.class);
        var service = new NotificacionExamenService(repository);
        List<NotificacionExamen> esperado = List.of(NotificacionExamen.builder()
                .notificacionexamenId(1L).facultadId(2).email("examen@um.edu.ar").build());
        when(repository.findAllByFacultadId(2)).thenReturn(esperado);

        assertThat(service.findAllByFacultadId(2)).isEqualTo(esperado);
    }

}

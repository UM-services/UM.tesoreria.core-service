package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.out.CoeficienteInflacionRepository;

class CoeficienteInflacionServiceTest {

    @Test
    void crudConservaBusquedaPorAnhoMesYErrores() {
        CoeficienteInflacionRepository repository = mock(CoeficienteInflacionRepository.class);
        var service = new CoeficienteInflacionService(repository);
        CoeficienteInflacion actual = CoeficienteInflacion.builder().coeficienteinflacionId(1L).anho(2026).mes(4)
                .coeficiente(new BigDecimal("1.25")).build();
        when(repository.findAll()).thenReturn(List.of(actual));
        when(repository.findByAnhoAndMes(2026, 4)).thenReturn(Optional.of(actual));
        when(repository.findById(1L)).thenReturn(Optional.of(actual));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.findAll()).containsExactly(actual);
        assertThat(service.findByUnique(2026, 4).getCoeficiente()).isEqualByComparingTo("1.25");
        assertThat(service.add(actual).getMes()).isEqualTo(4);
        CoeficienteInflacion cambio = CoeficienteInflacion.builder().anho(2026).mes(5)
                .coeficiente(new BigDecimal("1.50")).build();
        CoeficienteInflacion updated = service.update(cambio, 1L);
        ArgumentCaptor<CoeficienteInflacion> captor = ArgumentCaptor.forClass(CoeficienteInflacion.class);
        verify(repository, org.mockito.Mockito.times(2)).save(captor.capture());
        CoeficienteInflacion guardado = captor.getAllValues().get(1);
        assertThat(guardado.getCoeficienteinflacionId()).isEqualTo(1L);
        assertThat(guardado.getMes()).isEqualTo(5);
        assertThat(updated.getCoeficiente()).isEqualByComparingTo("1.50");

        when(repository.findByAnhoAndMes(2026, 9)).thenReturn(Optional.empty());
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findByUnique(2026, 9))
                .isInstanceOfSatisfying(CoeficienteInflacionException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find CoeficienteInflacion 2026/9"));
        assertThatThrownBy(() -> service.update(cambio, 99L))
                .isInstanceOfSatisfying(CoeficienteInflacionException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find CoeficienteInflacion 99"));
    }

}

package um.tesoreria.core.hexagonal.contable.ejercicio.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.ejercicio.application.exception.EjercicioNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.FindAllEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByFechaUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetLastEjercicioUseCase;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EjercicioServiceTest {

    @Mock GetEjercicioByFechaUseCase getByFecha;
    @Mock GetEjercicioByIdUseCase getById;
    @Mock GetLastEjercicioUseCase getLast;
    @Mock FindAllEjercicioUseCase findAll;

    EjercicioService service() {
        return new EjercicioService(getByFecha, getById, getLast, findAll);
    }

    @Test
    void delegaListadoPorIdYUltimo() {
        Ejercicio uno = Ejercicio.builder().ejercicioId(1).build();
        Ejercicio dos = Ejercicio.builder().ejercicioId(2).build();
        when(findAll.findAll()).thenReturn(List.of(dos, uno));
        when(getById.getEjercicioById(2)).thenReturn(Optional.of(dos));
        when(getLast.getLastEjercicio()).thenReturn(Optional.of(dos));

        assertThat(service().findAll()).containsExactly(dos, uno);
        assertThat(service().findByEjercicioId(2)).isSameAs(dos);
        assertThat(service().findLast()).isSameAs(dos);
    }

    @Test
    void inexistentePorIdOLastLanzaNoEncontrado() {
        when(getById.getEjercicioById(9)).thenReturn(Optional.empty());
        when(getLast.getLastEjercicio()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().findByEjercicioId(9))
                .isInstanceOf(EjercicioNoEncontradoException.class)
                .hasMessageContaining("9");
        assertThatThrownBy(() -> service().findLast())
                .isInstanceOf(EjercicioNoEncontradoException.class)
                .hasMessageContaining("Last");
    }

    @Test
    void buscaPorFechaYGetByFechaLanzaCuandoNoHayEjercicio() {
        LocalDate dia = LocalDate.parse("2026-06-30");
        Ejercicio ejercicio = Ejercicio.builder().ejercicioId(15).build();
        when(getByFecha.getEjercicioByFecha(dia)).thenReturn(Optional.of(ejercicio));
        when(getByFecha.getEjercicioByFecha(LocalDate.parse("2027-01-01"))).thenReturn(Optional.empty());

        assertThat(service().findByFecha(dia)).contains(ejercicio);
        assertThat(service().getByFecha(dia)).isSameAs(ejercicio);
        assertThatThrownBy(() -> service().getByFecha(LocalDate.parse("2027-01-01")))
                .isInstanceOf(EjercicioNoEncontradoException.class);
    }
}

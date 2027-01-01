package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.out.IngresoPeriodoRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IngresoPeriodoServiceTest {
    @Test
    void delegaLaConsultaPorPeriodo() {
        IngresoPeriodoRepository repository = mock(IngresoPeriodoRepository.class);
        var ingreso = IngresoPeriodo.builder().facultadId(2).geograficaId(3).tipopagoId(1).mes(4).anho(2026)
                .cantidad(2).total(new BigDecimal("120.50")).build();
        when(repository.findAllByAnhoAndMes(2026, 4)).thenReturn(List.of(ingreso));

        assertThat(new IngresoPeriodoService(repository).findAllByPeriodo(2026, 4)).containsExactly(ingreso);
    }
}

package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoSedePort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SearchOrdenesPagoUseCaseImplTest {

    private OrdenPagoConsultaRepository repository;
    private OrdenPagoSedePort sedePort;
    private SearchOrdenesPagoUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        repository = mock(OrdenPagoConsultaRepository.class);
        sedePort = mock(OrdenPagoSedePort.class);
        useCase = new SearchOrdenesPagoUseCaseImpl(repository, sedePort);
    }

    @Test
    void exigeEjercicio() {
        OrdenPagoFiltro filtro = new OrdenPagoFiltro(null, null, null, null, null, null, null);

        assertThatThrownBy(() -> useCase.search(filtro, 7L))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .hasMessageContaining("ejercicio");
        verifyNoInteractions(repository);
    }

    @Test
    void rechazaDesdePosteriorAHasta() {
        OrdenPagoFiltro filtro = new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 5, 2),
                LocalDate.of(2025, 5, 1), null, null, null);

        assertThatThrownBy(() -> useCase.search(filtro, 7L))
                .isInstanceOf(OrdenPagoValidacionException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void acotaLaConsultaALaSedeDelUsuario() {
        OrdenPagoFiltro filtro = new OrdenPagoFiltro(2025, 3, null, null, null, "luz", 99);
        OrdenPagoResumen fila = new OrdenPagoResumen(10L, 2025, 15L, 3, "Proveedor", "Benef", "Concepto",
                null, BigDecimal.TEN, null, 2);
        when(sedePort.resolverGeografica(7L)).thenReturn(2);
        when(repository.search(any())).thenReturn(List.of(fila));

        List<OrdenPagoResumen> resultado = useCase.search(filtro, 7L);

        assertThat(resultado).containsExactly(fila);
        verify(repository).search(new OrdenPagoFiltro(2025, 3, null, null, null, "luz", 2));
    }

    @Test
    void usuarioCentralVeTodasLasSedes() {
        OrdenPagoFiltro filtro = new OrdenPagoFiltro(2025, null, null, null, null, null, 4);
        when(sedePort.resolverGeografica(1L)).thenReturn(null);
        when(repository.search(any())).thenReturn(List.of());

        useCase.search(filtro, 1L);

        verify(repository).search(new OrdenPagoFiltro(2025, null, null, null, null, null, null));
    }
}

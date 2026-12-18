package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoSedePort;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UpdateOrdenPagoDatosUseCaseImplTest {

    private OrdenPagoConsultaRepository repository;
    private OrdenPagoSedePort sedePort;
    private UpdateOrdenPagoDatosUseCaseImpl useCase;

    private final OrdenPagoResumen ordenPago = new OrdenPagoResumen(10L, 2025, 15L, 3, "Proveedor", "Viejo",
            "Concepto viejo", null, new BigDecimal("1500.00"), null, 1);

    @BeforeEach
    void setUp() {
        repository = mock(OrdenPagoConsultaRepository.class);
        sedePort = mock(OrdenPagoSedePort.class);
        useCase = new UpdateOrdenPagoDatosUseCaseImpl(repository, sedePort);
    }

    @Test
    void actualizaBeneficiarioYConceptoNormalizados() {
        OrdenPagoResumen actualizada = new OrdenPagoResumen(10L, 2025, 15L, 3, "Proveedor", "Nuevo",
                "Concepto nuevo", null, new BigDecimal("1500.00"), null, 1);
        when(repository.findOrdenPago(10L)).thenReturn(Optional.of(ordenPago));
        when(repository.updateDatos(10L, new OrdenPagoDatos("Nuevo", "Concepto nuevo"))).thenReturn(actualizada);

        OrdenPagoResumen resultado = useCase.updateDatos(10L, new OrdenPagoDatos("  Nuevo ", " Concepto nuevo  "), 1L);

        assertThat(resultado).isEqualTo(actualizada);
        verify(sedePort).validarAlcanceGlobal(1L);
    }

    @Test
    void usuarioDeSedeNoPuedeEditar() {
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "sede"))
                .when(sedePort).validarAlcanceGlobal(5L);

        assertThatThrownBy(() -> useCase.updateDatos(10L, new OrdenPagoDatos("Nuevo", "Concepto"), 5L))
                .isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void validaCamposObligatoriosYLongitudes() {
        assertThatThrownBy(() -> useCase.updateDatos(10L, new OrdenPagoDatos(" ", null), 1L))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .satisfies(ex -> assertThat(((OrdenPagoValidacionException) ex).getErrores())
                        .containsExactly("El beneficiario es obligatorio", "El concepto es obligatorio"));

        assertThatThrownBy(() -> useCase.updateDatos(10L,
                new OrdenPagoDatos("x".repeat(129), "y".repeat(301)), 1L))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .satisfies(ex -> assertThat(((OrdenPagoValidacionException) ex).getErrores()).hasSize(2));

        verify(repository, never()).updateDatos(anyLong(), any());
    }

    @Test
    void rechazaCaracteresFueraDeLatin1() {
        assertThatThrownBy(() -> useCase.updateDatos(10L, new OrdenPagoDatos("Prueba 🎁", "Concepto"), 1L))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .satisfies(ex -> assertThat(((OrdenPagoValidacionException) ex).getErrores())
                        .containsExactly("El beneficiario tiene caracteres no admitidos"));

        assertThatThrownBy(() -> useCase.updateDatos(10L, new OrdenPagoDatos("Nuevo", "Concepto 🎁"), 1L))
                .isInstanceOf(OrdenPagoValidacionException.class)
                .satisfies(ex -> assertThat(((OrdenPagoValidacionException) ex).getErrores())
                        .containsExactly("El concepto tiene caracteres no admitidos"));

        verify(repository, never()).updateDatos(anyLong(), any());
    }

    @Test
    void ordenInexistenteDevuelveNoEncontrado() {
        when(repository.findOrdenPago(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.updateDatos(99L, new OrdenPagoDatos("Nuevo", "Concepto"), 1L))
                .isInstanceOf(OrdenPagoException.class);
        verify(repository, never()).updateDatos(anyLong(), any());
    }
}

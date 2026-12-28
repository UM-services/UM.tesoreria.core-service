package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.exception.FacultadPagoCuentaException;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in.GetFacultadPagoCuentaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FacultadPagoCuentaServiceTest {

    private final GetFacultadPagoCuentaByUniqueUseCase useCase =
            mock(GetFacultadPagoCuentaByUniqueUseCase.class);
    private final FacultadPagoCuentaService service = new FacultadPagoCuentaService(useCase);

    @Test
    void devuelveLaCuentaExistente() {
        FacultadPagoCuenta cuenta = FacultadPagoCuenta.builder()
                .facultadId(1).tipoPagoId(3).cuenta(new BigDecimal("111")).build();
        when(useCase.getByUnique(1, 3)).thenReturn(Optional.of(cuenta));

        assertThat(service.findByUnique(1, 3)).isSameAs(cuenta);
    }

    @Test
    void lanzaExcepcionConElMensajeLegacySiNoExiste() {
        when(useCase.getByUnique(1, 3)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByUnique(1, 3))
                .isInstanceOf(FacultadPagoCuentaException.class)
                .hasMessage("Cannot find FacultadPagoCuenta 1/3");
    }
}

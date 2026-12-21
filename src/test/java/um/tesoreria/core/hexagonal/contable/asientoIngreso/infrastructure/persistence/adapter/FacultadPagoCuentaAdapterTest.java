package um.tesoreria.core.hexagonal.contable.asientoIngreso.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.ports.in.GetFacultadPagoCuentaByUniqueUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FacultadPagoCuentaAdapterTest {

    @Test
    void mapeaSoloLaCuentaYDevuelveVacioSiNoExiste() {
        GetFacultadPagoCuentaByUniqueUseCase useCase = mock(GetFacultadPagoCuentaByUniqueUseCase.class);
        FacultadPagoCuentaAdapter adapter = new FacultadPagoCuentaAdapter(useCase);
        when(useCase.getByUnique(1, 3)).thenReturn(Optional.of(FacultadPagoCuenta.builder()
                .facultadId(1).tipoPagoId(3).cuenta(new BigDecimal("11100000001")).build()));
        when(useCase.getByUnique(2, 3)).thenReturn(Optional.empty());

        assertThat(adapter.findCuentaByFacultadIdAndTipoPagoId(1, 3))
                .contains(new BigDecimal("11100000001"));
        assertThat(adapter.findCuentaByFacultadIdAndTipoPagoId(2, 3)).isEmpty();
    }
}

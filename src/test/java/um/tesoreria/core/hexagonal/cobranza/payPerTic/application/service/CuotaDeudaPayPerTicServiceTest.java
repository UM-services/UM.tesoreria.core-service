package um.tesoreria.core.hexagonal.cobranza.payPerTic.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.CuotaDeudaPayPerTicRepository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CuotaDeudaPayPerTicServiceTest {

    @Test
    void delegaLaBusquedaPorVencimiento() {
        CuotaDeudaPayPerTicRepository repository = mock(CuotaDeudaPayPerTicRepository.class);
        OffsetDateTime desde = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime hasta = OffsetDateTime.of(2026, 4, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        CuotaDeudaPayPerTic cuota = CuotaDeudaPayPerTic.builder().chequeraCuotaId(1L).build();
        when(repository.findAllByVencimiento1Between(desde, hasta)).thenReturn(List.of(cuota));

        CuotaDeudaPayPerTicService service = new CuotaDeudaPayPerTicService(repository);

        assertThat(service.findAllByVencimiento1Between(desde, hasta)).containsExactly(cuota);
    }

}

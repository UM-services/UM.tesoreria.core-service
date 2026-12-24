package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaveAllChequeraCuotasUseCaseImplEmisionTest {

    @Mock
    private ChequeraCuotaRepository repository;
    @Mock
    private ObjectProvider<UpdateBarrasUseCase> updateBarrasUseCaseProvider;

    @InjectMocks
    private SaveAllChequeraCuotasUseCaseImpl useCase;

    @Test
    void saveAllEmisionConservaIdCodigoDeBarrasYI2Of5() {
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        var dato = new SaveAllChequeraCuotasUseCase.CuotaEmision(
                999L, 1L, 5, 2, 10L, 3, 2, 1, 3, 2026, 9,
                OffsetDateTime.parse("2026-03-01T00:00:00Z"), new BigDecimal("2100.00"),
                new BigDecimal("3000.00"), OffsetDateTime.parse("2026-03-11T00:00:00Z"),
                new BigDecimal("2300.00"), new BigDecimal("3000.00"),
                OffsetDateTime.parse("2026-03-26T00:00:00Z"), new BigDecimal("2500.00"),
                new BigDecimal("3000.00"), "1234567890123", "i2of5", (byte) 1, (byte) 0,
                (byte) 0, (byte) 0, 4);

        List<ChequeraCuota> resultado = useCase.saveAllEmision(List.of(dato));

        assertEquals(1, resultado.size());
        assertEquals(999L, resultado.get(0).getChequeraCuotaId());
        assertEquals("1234567890123", resultado.get(0).getCodigoBarras());
        assertEquals("i2of5", resultado.get(0).getI2Of5());
        assertEquals(4, resultado.get(0).getTramoId());
        assertEquals(new BigDecimal("2100.00"), resultado.get(0).getImporte1());
        verify(repository).saveAll(anyList());
    }
}

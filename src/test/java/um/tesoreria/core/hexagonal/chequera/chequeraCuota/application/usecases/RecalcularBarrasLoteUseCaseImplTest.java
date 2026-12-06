package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.RecalcularBarrasLoteResultado;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RecalcularBarrasUseCase;

import java.util.List;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecalcularBarrasLoteUseCaseImplTest {

    @Mock
    private RecalcularBarrasUseCase recalcularBarrasUseCase;

    private RecalcularBarrasLoteUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RecalcularBarrasLoteUseCaseImpl(recalcularBarrasUseCase);
    }

    @Test
    void recalculaYOmiteLasCuotasConDatosIncoherentes() {
        when(recalcularBarrasUseCase.recalcularBarras(1L))
                .thenReturn(ChequeraCuota.builder().chequeraCuotaId(1L).build());
        when(recalcularBarrasUseCase.recalcularBarras(2L))
                .thenThrow(new IllegalStateException("El 2do vencimiento es anterior al 1ro"));
        when(recalcularBarrasUseCase.recalcularBarras(3L))
                .thenThrow(new ChequeraCuotaException(3L));

        RecalcularBarrasLoteResultado resultado = useCase.recalcular(List.of(1L, 2L, 3L, 1L));

        assertThat(resultado.procesadas()).isEqualTo(3);
        assertThat(resultado.recalculadas()).isEqualTo(1);
        assertThat(resultado.omitidas())
                .extracting(RecalcularBarrasLoteResultado.Omitida::chequeraCuotaId)
                .containsExactly(2L, 3L);
        assertThat(resultado.omitidas().get(0).motivo()).contains("2do vencimiento");
        assertThat(resultado.omitidas().get(1).motivo()).isEqualTo("No existe la cuota");
    }

    @Test
    void rechazaLotesDemasiadoGrandes() {
        List<Long> ids = LongStream.rangeClosed(1, 2001).boxed().toList();

        assertThatThrownBy(() -> useCase.recalcular(ids))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("máximo");
    }

}

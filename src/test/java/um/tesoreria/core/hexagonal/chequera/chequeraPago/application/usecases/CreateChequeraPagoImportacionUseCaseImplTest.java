package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoImportacionUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateChequeraPagoImportacionUseCaseImplTest {

    @Mock
    private CreateChequeraPagoUseCase createChequeraPagoUseCase;

    @InjectMocks
    private CreateChequeraPagoImportacionUseCaseImpl useCase;

    @Test
    void componeElPagoConTodosLosCamposDeLaImportacion() {
        when(createChequeraPagoUseCase.createChequeraPago(any()))
                .thenReturn(ChequeraPago.builder().chequeraPagoId(33L).build());

        Long id = useCase.createChequeraPago(new CreateChequeraPagoImportacionUseCase.Request(
                6, 2, 123L, 1, 1, 2, 3, 3, 2026,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"),
                OffsetDateTime.parse("2026-03-17T00:00:00Z"),
                new BigDecimal("123.45"), "", "rapipago.txt", "", 10L, 10L, 7, 3));

        assertThat(id).isEqualTo(33L);
        ArgumentCaptor<ChequeraPago> captor = ArgumentCaptor.forClass(ChequeraPago.class);
        verify(createChequeraPagoUseCase).createChequeraPago(captor.capture());
        ChequeraPago pago = captor.getValue();
        assertThat(pago.getFacultadId()).isEqualTo(6);
        assertThat(pago.getChequeraSerieId()).isEqualTo(123L);
        assertThat(pago.getOrden()).isEqualTo(3);
        assertThat(pago.getAcreditacion()).isEqualTo(OffsetDateTime.parse("2026-03-17T00:00:00Z"));
        assertThat(pago.getArchivoBancoId()).isEqualTo(10L);
        assertThat(pago.getArchivoBancoIdAcreditacion()).isEqualTo(10L);
        assertThat(pago.getVerificador()).isEqualTo(7);
        assertThat(pago.getTipoPagoId()).isEqualTo(3);
        assertThat(pago.getImporte()).isEqualByComparingTo("123.45");
        assertThat(pago.getArchivo()).isEqualTo("rapipago.txt");
    }
}

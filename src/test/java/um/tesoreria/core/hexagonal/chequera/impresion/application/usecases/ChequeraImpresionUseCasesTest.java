package um.tesoreria.core.hexagonal.chequera.impresion.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionCabeceraRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionDetalleRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraImpresionUseCasesTest {

    private final ChequeraImpresionCabeceraRepository cabeceraRepository = mock(ChequeraImpresionCabeceraRepository.class);
    private final ChequeraImpresionDetalleRepository detalleRepository = mock(ChequeraImpresionDetalleRepository.class);

    @Test
    void touchUpdatesFechaAndSaves() {
        ChequeraImpresionCabecera cabecera = ChequeraImpresionCabecera.builder()
                .chequeraImpresionCabeceraId(1L).fecha(OffsetDateTime.parse("2026-01-01T00:00:00-03:00")).build();
        OffsetDateTime nueva = OffsetDateTime.parse("2026-02-01T00:00:00-03:00");
        when(cabeceraRepository.save(cabecera)).thenReturn(cabecera);

        ChequeraImpresionCabecera result = new TouchChequeraImpresionCabeceraUseCaseImpl(cabeceraRepository)
                .touchChequeraImpresionCabecera(cabecera, nueva);

        assertThat(result.getFecha()).isEqualTo(nueva);
        verify(cabeceraRepository).save(cabecera);
    }

    @Test
    void deleteCabeceraSkipsEmptyList() {
        new DeleteAllChequeraImpresionCabeceraByIdsUseCaseImpl(cabeceraRepository)
                .deleteAllChequeraImpresionCabeceraByIds(List.of());

        verify(cabeceraRepository, never()).deleteAllByChequeraImpresionCabeceraIdIn(any());
    }

    @Test
    void deleteDetalleSkipsEmptyCollection() {
        new DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCaseImpl(detalleRepository)
                .deleteAllChequeraImpresionDetalleByCabeceraIds(List.of());

        verify(detalleRepository, never()).deleteAllByChequeraImpresionCabeceraIdIn(any());
    }

    @Test
    void detailFindByCabeceraIdsDelegates() {
        var detalle = um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle.builder()
                .chequeraImpresionDetalleId(2L).chequeraImpresionCabeceraId(1L)
                .total(new BigDecimal("10.00")).build();
        when(detalleRepository.findAllByChequeraImpresionCabeceraIdIn(List.of(1L))).thenReturn(List.of(detalle));

        assertThat(new GetAllChequeraImpresionDetalleByCabeceraIdsUseCaseImpl(detalleRepository)
                .getAllChequeraImpresionDetalleByCabeceraIds(List.of(1L))).containsExactly(detalle);
    }
}

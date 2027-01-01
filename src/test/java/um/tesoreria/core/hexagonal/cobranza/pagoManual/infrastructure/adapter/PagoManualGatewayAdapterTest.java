package um.tesoreria.core.hexagonal.cobranza.pagoManual.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoManualUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.DeleteChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetNextOrdenUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManualNuevo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagoManualGatewayAdapterTest {

    @Mock private GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    @Mock private FindPagosByCuotaUseCase findPagosByCuotaUseCase;
    @Mock private GetNextOrdenUseCase getNextOrdenUseCase;
    @Mock private CreateChequeraPagoManualUseCase createChequeraPagoManualUseCase;
    @Mock private GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    @Mock private DeleteChequeraPagoUseCase deleteChequeraPagoUseCase;
    @Mock private MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;
    @Mock private GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;

    @Test
    void creaElPagoManualConservandoLaObservacionYRespetaLaSedeDeLaSerie() {
        var adapter = new PagoManualGatewayAdapter(getChequeraCuotaByIdUseCase, findPagosByCuotaUseCase,
                getNextOrdenUseCase, createChequeraPagoManualUseCase, getChequeraPagoByIdUseCase,
                deleteChequeraPagoUseCase, marcarPagoCuotaUseCase, getChequeraSerieByUniqueUseCase);
        when(getChequeraCuotaByIdUseCase.getChequeraCuotaById(99L)).thenReturn(Optional.of(ChequeraCuota.builder()
                .chequeraCuotaId(99L).facultadId(6).tipoChequeraId(2).chequeraSerieId(123L).productoId(1)
                .alternativaId(1).cuotaId(1).mes(3).anho(2026).importe1(new BigDecimal("100.00"))
                .baja((byte) 0).build()));
        when(createChequeraPagoManualUseCase.createChequeraPago(org.mockito.ArgumentMatchers.any()))
                .thenReturn(77L);
        when(getChequeraSerieByUniqueUseCase.getByUnique(6, 2, 123L))
                .thenReturn(Optional.of(ChequeraSerie.builder().geograficaId(4).build()));
        var nuevo = new PagoManualNuevo(99L, 6, 2, 123L, 1, 1, 1, 0, 3, 2026,
                OffsetDateTime.parse("2026-03-15T00:00:00Z"), new BigDecimal("100.00"), "Pago en efectivo", 2);

        assertThat(adapter.findCuotaById(99L)).isPresent();
        var pago = adapter.createPago(nuevo);

        assertThat(pago.chequeraPagoId()).isEqualTo(77L);
        assertThat(pago.observaciones()).isEqualTo("Pago en efectivo");
        assertThat(adapter.findGeograficaIdByChequeraSerie(6, 2, 123L)).isEqualTo(4);
        verify(createChequeraPagoManualUseCase).createChequeraPago(org.mockito.ArgumentMatchers.any());
    }
}

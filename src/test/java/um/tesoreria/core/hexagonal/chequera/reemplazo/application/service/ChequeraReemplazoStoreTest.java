package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraAlternativaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraTotalReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoGateway;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraReemplazoStoreTest {

    @Mock private ChequeraReemplazoRepository reemplazoRepository;
    @Mock private ChequeraReemplazoGateway gateway;
    @InjectMocks private ChequeraReemplazoStore store;

    @Test
    void copiarGuardaLaSerieYsusFilasEnLasTablasDeReemplazo() {
        ChequeraSerieReemplazo serie = serieReemplazo();
        when(gateway.findTotales(1, 2, 3L)).thenReturn(List.of(total()));
        when(gateway.findAlternativas(1, 2, 3L)).thenReturn(List.of(alternativa()));
        when(gateway.findCuotas(1, 2, 3L)).thenReturn(List.of(cuotaReemplazo()));
        when(gateway.findPagos(1, 2, 3L)).thenReturn(List.of(pagoReemplazo()));

        store.copiar(serie);

        ArgumentCaptor<ChequeraSerieReemplazo> serieCaptor = ArgumentCaptor.forClass(ChequeraSerieReemplazo.class);
        verify(reemplazoRepository).saveSerie(serieCaptor.capture());
        assertThat(serieCaptor.getValue().getPersonaId()).isEqualByComparingTo(BigDecimal.ONE);
        verify(reemplazoRepository).saveTotal(any());
        verify(reemplazoRepository).saveAlternativa(any());
        verify(reemplazoRepository).saveCuota(any());
        verify(reemplazoRepository).savePago(any());
    }

    @Test
    void restaurarGuardaLaSerieYsusFilasEnLasTablasRealesYBorraElReemplazo() {
        ChequeraSerieReemplazo reemplazo = serieReemplazo();
        when(gateway.crearSerie(reemplazo)).thenReturn(99L);
        when(reemplazoRepository.findTotalesByChequera(1, 2, 3L)).thenReturn(List.of(total()));
        when(reemplazoRepository.findAlternativasByChequera(1, 2, 3L)).thenReturn(List.of(alternativa()));
        when(reemplazoRepository.findCuotasByChequera(1, 2, 3L)).thenReturn(List.of(cuotaReemplazo()));
        when(reemplazoRepository.findPagosByChequera(1, 2, 3L)).thenReturn(List.of(pagoReemplazo()));

        store.restaurar(reemplazo);

        verify(gateway).crearSerie(reemplazo);
        verify(gateway).crearTotales(1, 2, 3L, List.of(total()));
        verify(gateway).crearAlternativas(1, 2, 3L, List.of(alternativa()));
        verify(gateway).crearCuotas(99L, List.of(cuotaReemplazo()));
        verify(gateway).crearPagos(List.of(pagoReemplazo()));
        verify(reemplazoRepository).deletePagosByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteCuotasByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteAlternativasByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteTotalesByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteSerieByUnique(1, 2, 3L);
    }

    private ChequeraSerieReemplazo serieReemplazo() {
        return ChequeraSerieReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .personaId(BigDecimal.ONE).documentoId(1).lectivoId(2026).arancelTipoId(7L).asentado(1)
                .geograficaId(4).fecha(OffsetDateTime.parse("2026-01-01T00:00:00-03:00")).cuotasPagadas(2)
                .observaciones("observación").alternativaId(1).algoPagado((byte) 1)
                .tipoImpresionId(1).usuarioId("usuario").build();
    }

    private ChequeraTotalReemplazo total() {
        return ChequeraTotalReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).total(new BigDecimal("100.00")).pagado(new BigDecimal("50.00")).build();
    }

    private ChequeraAlternativaReemplazo alternativa() {
        return ChequeraAlternativaReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).alternativaId(1).titulo("Contado").cuotas(3).build();
    }

    private ChequeraCuotaReemplazo cuotaReemplazo() {
        return ChequeraCuotaReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).alternativaId(1).cuotaId(1).mes(1).anho(2026).arancelTipoId(7)
                .importe1(new BigDecimal("100.00")).importe1Original(new BigDecimal("100.00"))
                .pagado((byte) 1).baja((byte) 0).manual((byte) 0).compensada((byte) 0).build();
    }

    private ChequeraPagoReemplazo pagoReemplazo() {
        return ChequeraPagoReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).alternativaId(1).cuotaId(1).orden(0).mes(1).anho(2026)
                .importe(new BigDecimal("50.00")).build();
    }
}

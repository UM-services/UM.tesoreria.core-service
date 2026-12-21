package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.service.ChequeraAlternativaService;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service.ChequeraPagoService;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.service.ChequeraTotalService;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.*;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraReemplazoStoreTest {

    @Mock private ChequeraReemplazoRepository reemplazoRepository;
    @Mock private ChequeraSerieService chequeraSerieService;
    @Mock private ChequeraTotalService chequeraTotalService;
    @Mock private ChequeraAlternativaService chequeraAlternativaService;
    @Mock private ChequeraCuotaService chequeraCuotaService;
    @Mock private ChequeraPagoService chequeraPagoService;
    @InjectMocks private ChequeraReemplazoStore store;

    @Test
    void copiarGuardaLaSerieYsusFilasEnLasTablasDeReemplazo() {
        ChequeraSerie serie = serie();
        when(chequeraTotalService.findAllByChequera(1, 2, 3L)).thenReturn(List.of(total()));
        when(chequeraAlternativaService.findAllByChequera(1, 2, 3L)).thenReturn(List.of(alternativa()));
        when(chequeraCuotaService.findAllByChequera(1, 2, 3L)).thenReturn(List.of(cuota()));
        when(chequeraPagoService.findAllByChequera(1, 2, 3L)).thenReturn(List.of(pago()));

        store.copiar(serie);

        ArgumentCaptor<ChequeraSerieReemplazo> serieCaptor = ArgumentCaptor.forClass(ChequeraSerieReemplazo.class);
        verify(reemplazoRepository).saveSerie(serieCaptor.capture());
        ChequeraSerieReemplazo guardada = serieCaptor.getValue();
        assertThat(guardada.getFacultadId()).isEqualTo(1);
        assertThat(guardada.getTipoChequeraId()).isEqualTo(2);
        assertThat(guardada.getChequeraSerieId()).isEqualTo(3L);
        assertThat(guardada.getPersonaId()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(guardada.getDocumentoId()).isEqualTo(1);
        assertThat(guardada.getLectivoId()).isEqualTo(2026);
        assertThat(guardada.getArancelTipoId()).isEqualTo(7L);
        assertThat(guardada.getAsentado()).isEqualTo(1);
        assertThat(guardada.getAlgoPagado()).isEqualTo((byte) 1);

        ArgumentCaptor<ChequeraTotalReemplazo> totalCaptor = ArgumentCaptor.forClass(ChequeraTotalReemplazo.class);
        verify(reemplazoRepository).saveTotal(totalCaptor.capture());
        assertThat(totalCaptor.getValue().getProductoId()).isEqualTo(10);
        assertThat(totalCaptor.getValue().getTotal()).isEqualByComparingTo("100.00");

        ArgumentCaptor<ChequeraAlternativaReemplazo> alternativaCaptor =
                ArgumentCaptor.forClass(ChequeraAlternativaReemplazo.class);
        verify(reemplazoRepository).saveAlternativa(alternativaCaptor.capture());
        assertThat(alternativaCaptor.getValue().getAlternativaId()).isEqualTo(1);
        assertThat(alternativaCaptor.getValue().getTitulo()).isEqualTo("Contado");

        ArgumentCaptor<ChequeraCuotaReemplazo> cuotaCaptor = ArgumentCaptor.forClass(ChequeraCuotaReemplazo.class);
        verify(reemplazoRepository).saveCuota(cuotaCaptor.capture());
        assertThat(cuotaCaptor.getValue().getCuotaId()).isEqualTo(1);
        assertThat(cuotaCaptor.getValue().getImporte1()).isEqualByComparingTo("100.00");
        assertThat(cuotaCaptor.getValue().getArancelTipoId()).isEqualTo(7);

        ArgumentCaptor<ChequeraPagoReemplazo> pagoCaptor = ArgumentCaptor.forClass(ChequeraPagoReemplazo.class);
        verify(reemplazoRepository).savePago(pagoCaptor.capture());
        assertThat(pagoCaptor.getValue().getCuotaId()).isEqualTo(1);
        assertThat(pagoCaptor.getValue().getImporte()).isEqualByComparingTo("50.00");
    }

    @Test
    void restaurarGuardaLaSerieYsusFilasEnLasTablasRealesYBorraElReemplazo() {
        ChequeraSerieReemplazo reemplazo = serieReemplazo();
        ChequeraSerie guardada = serie();
        guardada.setChequeraId(99L);
        when(chequeraSerieService.add(any())).thenReturn(guardada);
        when(reemplazoRepository.findTotalesByChequera(1, 2, 3L))
                .thenReturn(List.of(ChequeraTotalReemplazo.builder().facultadId(1).tipoChequeraId(2)
                        .chequeraSerieId(3L).productoId(10).total(new BigDecimal("100.00"))
                        .pagado(new BigDecimal("50.00")).build()));
        when(reemplazoRepository.findAlternativasByChequera(1, 2, 3L))
                .thenReturn(List.of(ChequeraAlternativaReemplazo.builder().facultadId(1).tipoChequeraId(2)
                        .chequeraSerieId(3L).productoId(10).alternativaId(1).titulo("Contado").cuotas(3).build()));
        when(reemplazoRepository.findCuotasByChequera(1, 2, 3L))
                .thenReturn(List.of(cuotaReemplazo()));
        when(reemplazoRepository.findPagosByChequera(1, 2, 3L))
                .thenReturn(List.of(pagoReemplazo()));

        store.restaurar(reemplazo);

        ArgumentCaptor<ChequeraSerie> serieCaptor = ArgumentCaptor.forClass(ChequeraSerie.class);
        verify(chequeraSerieService).add(serieCaptor.capture());
        assertThat(serieCaptor.getValue().getChequeraId()).isNull();
        assertThat(serieCaptor.getValue().getFacultadId()).isEqualTo(1);
        assertThat(serieCaptor.getValue().getPersonaId()).isEqualByComparingTo(BigDecimal.ONE);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ChequeraCuota>> cuotasCaptor = ArgumentCaptor.forClass(List.class);
        verify(chequeraCuotaService).saveAll(cuotasCaptor.capture());
        assertThat(cuotasCaptor.getValue()).hasSize(1);
        assertThat(cuotasCaptor.getValue().getFirst().getChequeraId()).isEqualTo(99L);

        verify(chequeraTotalService).saveAll(any());
        verify(chequeraAlternativaService).saveAll(any());
        verify(chequeraPagoService).create(any());
        verify(reemplazoRepository).deletePagosByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteCuotasByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteAlternativasByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteTotalesByChequera(1, 2, 3L);
        verify(reemplazoRepository).deleteSerieByUnique(1, 2, 3L);
    }

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).personaId(BigDecimal.ONE)
                .documentoId(1).lectivoId(2026).arancelTipoId(7).asentado((byte) 1).geograficaId(4)
                .fecha(OffsetDateTime.parse("2026-01-01T00:00:00-03:00")).cuotasPagadas(2)
                .observaciones("observación").alternativaId(1).algoPagado((byte) 1)
                .tipoImpresionId(1).usuarioId("usuario").build();
    }

    private ChequeraSerieReemplazo serieReemplazo() {
        return ChequeraSerieReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .personaId(BigDecimal.ONE).documentoId(1).lectivoId(2026).arancelTipoId(7L).asentado(1)
                .geograficaId(4).fecha(OffsetDateTime.parse("2026-01-01T00:00:00-03:00")).cuotasPagadas(2)
                .observaciones("observación").alternativaId(1).algoPagado((byte) 1)
                .tipoImpresionId(1).usuarioId("usuario").build();
    }

    private ChequeraTotal total() {
        return ChequeraTotal.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).productoId(10)
                .total(new BigDecimal("100.00")).pagado(new BigDecimal("50.00")).build();
    }

    private ChequeraAlternativa alternativa() {
        ChequeraAlternativa alternativa = new ChequeraAlternativa();
        alternativa.setFacultadId(1); alternativa.setTipoChequeraId(2); alternativa.setChequeraSerieId(3L);
        alternativa.setProductoId(10); alternativa.setAlternativaId(1); alternativa.setTitulo("Contado");
        alternativa.setCuotas(3);
        return alternativa;
    }

    private ChequeraCuota cuota() {
        return ChequeraCuota.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).productoId(10)
                .alternativaId(1).cuotaId(1).mes(1).anho(2026).arancelTipoId(7)
                .importe1(new BigDecimal("100.00")).importe1Original(new BigDecimal("100.00"))
                .pagado((byte) 1).baja((byte) 0).manual((byte) 0).compensada((byte) 0).build();
    }

    private ChequeraCuotaReemplazo cuotaReemplazo() {
        return ChequeraCuotaReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).alternativaId(1).cuotaId(1).mes(1).anho(2026).arancelTipoId(7)
                .importe1(new BigDecimal("100.00")).importe1Original(new BigDecimal("100.00"))
                .pagado((byte) 1).baja((byte) 0).manual((byte) 0).compensada((byte) 0).build();
    }

    private ChequeraPago pago() {
        return ChequeraPago.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).productoId(10)
                .alternativaId(1).cuotaId(1).orden(0).mes(1).anho(2026).importe(new BigDecimal("50.00")).build();
    }

    private ChequeraPagoReemplazo pagoReemplazo() {
        return ChequeraPagoReemplazo.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .productoId(10).alternativaId(1).cuotaId(1).orden(0).mes(1).anho(2026)
                .importe(new BigDecimal("50.00")).build();
    }
}

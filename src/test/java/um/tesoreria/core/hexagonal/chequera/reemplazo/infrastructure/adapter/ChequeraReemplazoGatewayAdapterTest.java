package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraWithoutAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SpoterChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RestaurarChequeraCuotasReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CrearChequeraPagoReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CrearChequeraSerieReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindAllTotalByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.SpoterChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ControlReemplazo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraReemplazoGatewayAdapterTest {

    @Mock private GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock private FindAllTotalByChequeraUseCase findTotalUseCase;
    @Mock private GetChequeraAlternativaByChequeraWithoutAlternativaUseCase findAlternativaUseCase;
    @Mock private FindAllCuotasByChequeraUseCase findCuotaUseCase;
    @Mock private FindPagosByChequeraUseCase findPagoUseCase;
    @Mock private CrearChequeraSerieReemplazoUseCase crearSerieUseCase;
    @Mock private SpoterChequeraTotalUseCase sporterTotalUseCase;
    @Mock private SpoterChequeraAlternativaUseCase sporterAlternativaUseCase;
    @Mock private RestaurarChequeraCuotasReemplazoUseCase restaurarCuotasUseCase;
    @Mock private CrearChequeraPagoReemplazoUseCase crearPagoUseCase;
    @Mock private ChequeraSerieControlUseCase controlUseCase;
    @Mock private ChequeraFacadeUseCase chequeraFacadeUseCase;

    private ChequeraReemplazoGatewayAdapter adapter() {
        return new ChequeraReemplazoGatewayAdapter(getChequeraSerieByUniqueUseCase, findTotalUseCase,
                findAlternativaUseCase, findCuotaUseCase, findPagoUseCase, crearSerieUseCase, sporterTotalUseCase,
                sporterAlternativaUseCase, restaurarCuotasUseCase, crearPagoUseCase, controlUseCase,
                chequeraFacadeUseCase);
    }

    @Test
    void mapeaLaSerieConDefaultsYDelegaCreacionControlYBorrado() {
        when(getChequeraSerieByUniqueUseCase.getByUnique(1, 2, 3L)).thenReturn(Optional.of(
                ChequeraSerie.builder().facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                        .personaId(BigDecimal.ONE).documentoId(1).lectivoId(2026).build()));
        when(crearSerieUseCase.crear(any())).thenReturn(99L);
        when(controlUseCase.findOptionalByUnique(1, 2, 3L)).thenReturn(Optional.empty());
        when(controlUseCase.addControl(1, 2, 3L)).thenReturn(ChequeraSerieControl.builder()
                .chequeraSerieControlId(8L).facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .reemplazada((byte) 0).eliminada((byte) 0).build());

        ChequeraSerieReemplazo serie = adapter().findSerie(1, 2, 3L).orElseThrow();
        assertThat(serie.getAsentado()).isZero();
        assertThat(serie.getObservaciones()).isEmpty();
        assertThat(serie.getFecha()).isNotNull();
        assertThat(adapter().crearSerie(serie)).isEqualTo(99L);

        ControlReemplazo control = adapter().findOrCreateControl(1, 2, 3L);
        assertThat(control.getChequeraSerieControlId()).isEqualTo(8L);
        control.setReemplazada((byte) 1);
        control.setFacultadIdNueva(1);
        control.setTipoChequeraIdNueva(5);
        control.setChequeraSerieIdNueva(9L);
        control.setEliminada((byte) 0);
        adapter().updateControl(control);
        verify(controlUseCase).updateControl(8L, (byte) 1, 1, 5, 9L, (byte) 0);
        adapter().deleteRowsByChequera(1, 2, 3L);
        verify(chequeraFacadeUseCase).deleteRowsByChequera(1, 2, 3L);
    }
}

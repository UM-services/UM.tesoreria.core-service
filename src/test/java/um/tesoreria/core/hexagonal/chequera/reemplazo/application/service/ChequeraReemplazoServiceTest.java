package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.dto.ReemplazoChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraReemplazoServiceTest {

    @Mock
    private ChequeraReemplazoStore store;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private ChequeraSerieControlUseCase chequeraSerieControlUseCase;
    @Mock
    private ChequeraFacadeUseCase chequeraService;
    @InjectMocks
    private ChequeraReemplazoService service;

    @Test
    void reemplazaCopiaActualizaControlYBorraLasFilasReales() {
        ChequeraSerie origen = serie(1, 2, 3L);
        ChequeraSerie destino = serie(1, 5, 9L);
        ReemplazoChequeraRequest request = request(origen, destino);
        ChequeraSerieControl control = control();

        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(origen);
        when(chequeraSerieService.findByUnique(1, 5, 9L)).thenReturn(destino);
        when(store.findSerieReemplazo(1, 2, 3L)).thenReturn(Optional.empty());
        when(chequeraSerieControlUseCase.findByUnique(1, 2, 3L)).thenReturn(control);

        service.reemplazar(request);

        verify(store).copiar(origen);
        assertThat(control.getReemplazada()).isEqualTo((byte) 1);
        assertThat(control.getFacultadIdNueva()).isEqualTo(1);
        assertThat(control.getTipoChequeraIdNueva()).isEqualTo(5);
        assertThat(control.getChequeraSerieIdNueva()).isEqualTo(9L);
        verify(chequeraSerieControlUseCase).update(control, control.getChequeraSerieControlId());
        verify(chequeraService).deleteRowsByChequera(1, 2, 3L);
    }

    @Test
    void noPermiteReemplazarLaMismaChequera() {
        ChequeraSerie origen = serie(1, 2, 3L);

        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(origen);
        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(origen);

        assertThatThrownBy(() -> service.reemplazar(request(origen, origen)))
                .isInstanceOf(ReemplazoInvalidoException.class);

        verify(store, never()).copiar(any());
        verify(chequeraService, never()).deleteRowsByChequera(any(), any(), any());
    }

    @Test
    void noPermiteReemplazarEntrePersonasDistintas() {
        ChequeraSerie origen = serie(1, 2, 3L);
        ChequeraSerie destino = serie(1, 5, 9L);
        destino.setPersonaId(new BigDecimal("999"));

        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(origen);
        when(chequeraSerieService.findByUnique(1, 5, 9L)).thenReturn(destino);

        assertThatThrownBy(() -> service.reemplazar(request(origen, destino)))
                .isInstanceOf(ReemplazoInvalidoException.class);

        verify(store, never()).copiar(any());
    }

    @Test
    void noPermiteReemplazarDosVecesLaMismaChequera() {
        ChequeraSerie origen = serie(1, 2, 3L);
        ChequeraSerie destino = serie(1, 5, 9L);

        when(chequeraSerieService.findByUnique(1, 2, 3L)).thenReturn(origen);
        when(chequeraSerieService.findByUnique(1, 5, 9L)).thenReturn(destino);
        when(store.findSerieReemplazo(1, 2, 3L)).thenReturn(Optional.of(new ChequeraSerieReemplazo()));

        assertThatThrownBy(() -> service.reemplazar(request(origen, destino)))
                .isInstanceOf(ChequeraYaReemplazadaException.class);

        verify(store, never()).copiar(any());
    }

    @Test
    void deshacerRestauraYReseteaElControl() {
        ChequeraSerieReemplazo reemplazo = new ChequeraSerieReemplazo();
        reemplazo.setFacultadId(1);
        reemplazo.setTipoChequeraId(2);
        reemplazo.setChequeraSerieId(3L);
        ChequeraSerieControl control = control();
        control.setReemplazada((byte) 1);
        control.setFacultadIdNueva(1);
        control.setTipoChequeraIdNueva(5);
        control.setChequeraSerieIdNueva(9L);

        when(store.findSerieReemplazoById(10L)).thenReturn(reemplazo);
        when(chequeraSerieControlUseCase.findByUnique(1, 2, 3L)).thenReturn(control);

        service.deshacer(10L);

        verify(store).restaurar(reemplazo);
        assertThat(control.getReemplazada()).isZero();
        assertThat(control.getFacultadIdNueva()).isNull();
        assertThat(control.getTipoChequeraIdNueva()).isNull();
        assertThat(control.getChequeraSerieIdNueva()).isNull();
        verify(chequeraSerieControlUseCase).update(control, control.getChequeraSerieControlId());
    }

    private ChequeraSerie serie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return ChequeraSerie.builder()
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .personaId(BigDecimal.ONE)
                .documentoId(1)
                .lectivoId(2026)
                .build();
    }

    private ReemplazoChequeraRequest request(ChequeraSerie origen, ChequeraSerie destino) {
        return ReemplazoChequeraRequest.builder()
                .facultadId(origen.getFacultadId())
                .tipoChequeraId(origen.getTipoChequeraId())
                .chequeraSerieId(origen.getChequeraSerieId())
                .facultadIdNueva(destino.getFacultadId())
                .tipoChequeraIdNueva(destino.getTipoChequeraId())
                .chequeraSerieIdNueva(destino.getChequeraSerieId())
                .build();
    }

    private ChequeraSerieControl control() {
        ChequeraSerieControl control = new ChequeraSerieControl();
        control.setChequeraSerieControlId(99L);
        control.setFacultadId(1);
        control.setTipoChequeraId(2);
        control.setChequeraSerieId(3L);
        return control;
    }

}

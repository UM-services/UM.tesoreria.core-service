package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraSerieReemplazoNoEncontradaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraYaReemplazadaException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ReemplazoInvalidoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ControlReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ReemplazoChequeraSolicitud;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoGateway;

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
    private ChequeraReemplazoGateway gateway;
    @InjectMocks
    private ChequeraReemplazoService service;

    @Test
    void reemplazaCopiaActualizaControlYBorraLasFilasReales() {
        ChequeraSerieReemplazo origen = serie(1, 2, 3L);
        ChequeraSerieReemplazo destino = serie(1, 5, 9L);
        ReemplazoChequeraSolicitud request = request(origen, destino);
        ControlReemplazo control = control();

        when(gateway.findSerie(1, 2, 3L)).thenReturn(Optional.of(origen));
        when(gateway.findSerie(1, 5, 9L)).thenReturn(Optional.of(destino));
        when(store.findSerieReemplazo(1, 2, 3L)).thenReturn(Optional.empty());
        when(gateway.findOrCreateControl(1, 2, 3L)).thenReturn(control);

        service.reemplazar(request);

        verify(store).copiar(origen);
        assertThat(control.getReemplazada()).isEqualTo((byte) 1);
        assertThat(control.getFacultadIdNueva()).isEqualTo(1);
        assertThat(control.getTipoChequeraIdNueva()).isEqualTo(5);
        assertThat(control.getChequeraSerieIdNueva()).isEqualTo(9L);
        verify(gateway).updateControl(control);
        verify(gateway).deleteRowsByChequera(1, 2, 3L);
    }

    @Test
    void noPermiteReemplazarLaMismaChequera() {
        ChequeraSerieReemplazo origen = serie(1, 2, 3L);

        when(gateway.findSerie(1, 2, 3L)).thenReturn(Optional.of(origen));

        assertThatThrownBy(() -> service.reemplazar(request(origen, origen)))
                .isInstanceOf(ReemplazoInvalidoException.class);

        verify(store, never()).copiar(any());
        verify(gateway, never()).deleteRowsByChequera(any(), any(), any());
    }

    @Test
    void noPermiteReemplazarEntrePersonasDistintas() {
        ChequeraSerieReemplazo origen = serie(1, 2, 3L);
        ChequeraSerieReemplazo destino = serie(1, 5, 9L);
        destino.setPersonaId(new BigDecimal("999"));

        when(gateway.findSerie(1, 2, 3L)).thenReturn(Optional.of(origen));
        when(gateway.findSerie(1, 5, 9L)).thenReturn(Optional.of(destino));

        assertThatThrownBy(() -> service.reemplazar(request(origen, destino)))
                .isInstanceOf(ReemplazoInvalidoException.class);

        verify(store, never()).copiar(any());
    }

    @Test
    void noPermiteReemplazarDosVecesLaMismaChequera() {
        ChequeraSerieReemplazo origen = serie(1, 2, 3L);
        ChequeraSerieReemplazo destino = serie(1, 5, 9L);

        when(gateway.findSerie(1, 2, 3L)).thenReturn(Optional.of(origen));
        when(gateway.findSerie(1, 5, 9L)).thenReturn(Optional.of(destino));
        when(store.findSerieReemplazo(1, 2, 3L)).thenReturn(Optional.of(new ChequeraSerieReemplazo()));

        assertThatThrownBy(() -> service.reemplazar(request(origen, destino)))
                .isInstanceOf(ChequeraYaReemplazadaException.class);

        verify(store, never()).copiar(any());
    }

    @Test
    void fallaCuandoLaChequeraOrigenNoExiste() {
        when(gateway.findSerie(1, 2, 3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reemplazar(new ReemplazoChequeraSolicitud(1, 2, 3L, 1, 5, 9L)))
                .isInstanceOf(ChequeraSerieReemplazoNoEncontradaException.class)
                .hasMessage("Cannot find ChequeraSerie 1/2/3");
    }

    @Test
    void deshacerRestauraYReseteaElControl() {
        ChequeraSerieReemplazo reemplazo = new ChequeraSerieReemplazo();
        reemplazo.setFacultadId(1);
        reemplazo.setTipoChequeraId(2);
        reemplazo.setChequeraSerieId(3L);
        ControlReemplazo control = control();
        control.setReemplazada((byte) 1);
        control.setFacultadIdNueva(1);
        control.setTipoChequeraIdNueva(5);
        control.setChequeraSerieIdNueva(9L);

        when(store.findSerieReemplazoById(10L)).thenReturn(reemplazo);
        when(gateway.findOrCreateControl(1, 2, 3L)).thenReturn(control);

        service.deshacer(10L);

        verify(store).restaurar(reemplazo);
        assertThat(control.getReemplazada()).isZero();
        assertThat(control.getFacultadIdNueva()).isNull();
        assertThat(control.getTipoChequeraIdNueva()).isNull();
        assertThat(control.getChequeraSerieIdNueva()).isNull();
        verify(gateway).updateControl(control);
    }

    private ChequeraSerieReemplazo serie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return ChequeraSerieReemplazo.builder()
                .facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId)
                .chequeraSerieId(chequeraSerieId)
                .personaId(BigDecimal.ONE)
                .documentoId(1)
                .lectivoId(2026)
                .build();
    }

    private ReemplazoChequeraSolicitud request(ChequeraSerieReemplazo origen, ChequeraSerieReemplazo destino) {
        return new ReemplazoChequeraSolicitud(origen.getFacultadId(), origen.getTipoChequeraId(),
                origen.getChequeraSerieId(), destino.getFacultadId(), destino.getTipoChequeraId(),
                destino.getChequeraSerieId());
    }

    private ControlReemplazo control() {
        return ControlReemplazo.builder()
                .chequeraSerieControlId(99L)
                .facultadId(1)
                .tipoChequeraId(2)
                .chequeraSerieId(3L)
                .build();
    }
}

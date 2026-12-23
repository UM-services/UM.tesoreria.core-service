package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ChequeraSerieBajaData;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.CuotaProcesoBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.ProcessBajaGateway;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessBajaServiceTest {

    private static final Integer FACULTAD_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 517;
    private static final Long CHEQUERA_SERIE_ID = 2788L;

    @Mock ProcessBajaGateway gateway;

    private ProcessBajaService service() {
        return new ProcessBajaService(gateway);
    }

    @Test
    void haceLaBajaCuandoLaChequeraSerieExiste() {
        when(gateway.findChequeraSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(new ChequeraSerieBajaData(1)));
        when(gateway.findBajaIdByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.empty());
        when(gateway.findCuotasByChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(List.of());
        when(gateway.findPendientesBaja(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, 1))
                .thenReturn(List.of());
        var baja = BajaProceso.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z")).build();

        assertThat(service().makeBaja(baja)).isTrue();

        verify(gateway).saveBaja(baja);
        assertThat(baja.getEgresado()).isEqualTo((byte) 0);
    }

    @Test
    void procesaCuotasYDebitosAlHacerLaBaja() {
        when(gateway.findChequeraSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(new ChequeraSerieBajaData(1)));
        when(gateway.findBajaIdByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.empty());
        var cuota = new CuotaProcesoBaja(9L, FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID,
                1, 1, 2, 12, 2026);
        when(gateway.findCuotasByChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(List.of(cuota));
        when(gateway.findDebitoIdsAsociados(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, 1, 1, 2))
                .thenReturn(List.of(50L));
        when(gateway.findPendientesBaja(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, 1))
                .thenReturn(List.of(cuota));
        var baja = BajaProceso.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z")).build();

        service().makeBaja(baja);

        verify(gateway).updateCuotaBaja(9L, (byte) 0);
        verify(gateway).updateCuotaBaja(9L, (byte) 1);
        verify(gateway).updateDebitoFechaBaja(50L, null);
        verify(gateway).updateDebitoFechaBaja(50L, baja.getFecha());
    }

    @Test
    void chequeraSerieInexistenteDevuelveNotFoundYNoInsertaLaBaja() {
        when(gateway.findChequeraSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.empty());
        var baja = BajaProceso.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z")).build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
        verify(gateway, never()).saveBaja(any());
    }

    @Test
    void fechaNulaDevuelveBadRequest() {
        var baja = BajaProceso.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(gateway);
    }

    @Test
    void faltanIdentificadoresDevuelveBadRequest() {
        var baja = BajaProceso.builder()
                .facultadId(FACULTAD_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z")).build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(gateway);
    }

    @Test
    void elUndoSeExponeComoPostYNoComoGet() throws NoSuchMethodException {
        var method = um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.controller.ProcessBajaController.class
                .getMethod("undoBaja", Integer.class, Integer.class, Long.class);
        assertThat(method.getAnnotation(org.springframework.web.bind.annotation.PostMapping.class)).isNotNull();
        assertThat(method.getAnnotation(org.springframework.web.bind.annotation.GetMapping.class)).isNull();
    }

    @Test
    void bajaNulaDevuelveBadRequest() {
        assertThatThrownBy(() -> service().makeBaja(null))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(gateway);
    }
}

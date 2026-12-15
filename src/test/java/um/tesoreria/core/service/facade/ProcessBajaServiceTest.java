package um.tesoreria.core.service.facade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.controller.facade.ProcessBajaController;
import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraSerieMapper;
import um.tesoreria.core.service.DebitoService;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessBajaServiceTest {

    private static final Integer FACULTAD_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 517;
    private static final Long CHEQUERA_SERIE_ID = 2788L;

    @Mock
    private ChequeraCuotaService chequeraCuotaService;
    @Mock
    private DebitoService debitoService;
    @Mock
    private BajaService bajaService;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private ChequeraSerieMapper chequeraSerieMapper;

    private ProcessBajaService service() {
        return new ProcessBajaService(chequeraCuotaService, debitoService, bajaService, chequeraSerieService,
                chequeraSerieMapper);
    }

    @Test
    void haceLaBajaCuandoLaChequeraSerieExiste() {
        var serie = ChequeraSerie.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .alternativaId(1).build();
        var serieEntity = mock(ChequeraSerieEntity.class);
        when(serieEntity.getAlternativaId()).thenReturn(1);
        when(chequeraSerieService.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID)).thenReturn(serie);
        when(bajaService.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenThrow(new BajaException(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID));
        when(bajaService.add(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(chequeraCuotaService.findAllByChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(java.util.List.of());
        when(chequeraSerieMapper.toEntity(serie)).thenReturn(serieEntity);
        when(chequeraCuotaService.findAllPendientesBaja(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, 1))
                .thenReturn(java.util.List.of());
        var baja = BajaEntity.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z"))
                .build();

        assertThat(service().makeBaja(baja)).isTrue();

        var order = inOrder(chequeraSerieService, bajaService);
        order.verify(chequeraSerieService).findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID);
        order.verify(bajaService).add(baja);
        assertThat(baja.getChequeraSerie()).isSameAs(serieEntity);
    }

    @Test
    void chequeraSerieInexistenteDevuelveNotFoundYNoInsertaLaBaja() {
        when(chequeraSerieService.findByUnique(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenThrow(new ChequeraSerieException(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID));
        var baja = BajaEntity.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z"))
                .build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.NOT_FOUND));
        verifyNoInteractions(bajaService);

        verify(chequeraCuotaService, never()).findAllByChequera(any(), any(), any());
    }

    @Test
    void fechaNulaDevuelveBadRequest() {
        var baja = BajaEntity.builder()
                .facultadId(FACULTAD_ID).tipoChequeraId(TIPO_CHEQUERA_ID).chequeraSerieId(CHEQUERA_SERIE_ID)
                .build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(chequeraSerieService, bajaService);
    }

    @Test
    void faltanIdentificadoresDevuelveBadRequest() {
        var baja = BajaEntity.builder()
                .facultadId(FACULTAD_ID)
                .fecha(OffsetDateTime.parse("2026-12-15T10:00:00Z"))
                .build();

        assertThatThrownBy(() -> service().makeBaja(baja))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(chequeraSerieService, bajaService);
    }

    @Test
    void elUndoSeExponeComoPostYNoComoGet() throws NoSuchMethodException {
        var method = ProcessBajaController.class.getMethod("undoBaja", Integer.class, Integer.class, Long.class);

        assertThat(method.getAnnotation(PostMapping.class)).isNotNull();
        assertThat(method.getAnnotation(GetMapping.class)).isNull();
    }

    @Test
    void bajaNulaDevuelveBadRequest() {
        assertThatThrownBy(() -> service().makeBaja(null))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(e -> assertThat(((ResponseStatusException) e).getStatusCode())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
        verifyNoInteractions(chequeraSerieService, bajaService);
    }
}

package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.emision.application.exception.EmisionException;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ArancelTipoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SolicitudEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.TipoChequeraEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.NumeradorChequeraPort;
import um.tesoreria.core.hexagonal.chequera.emision.domain.service.ReglasEmision;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Regresión del riesgo R3/R7: emitir un borrador construido desde una serie con beca no debe
 * borrar la beca ni el hpum de la serie.
 */
@ExtendWith(MockitoExtension.class)
class EmisionChequeraServiceTest {

    @Mock
    private BorradorEmisionService borradorEmisionService;
    @Mock
    private BorradorFactory borradorFactory;
    @Mock
    private BorradorChequeraRepository borradorRepository;
    @Mock
    private NumeradorChequeraPort numeradorChequeraPort;
    @Mock
    private EmisionSerieGateway serieGateway;
    @Mock
    private EmisionCuotaGateway cuotaGateway;
    @Mock
    private EmisionCatalogoGateway catalogoGateway;
    @Mock
    private EmisionBajaGateway bajaGateway;
    @Mock
    private EmisionPersonaGateway personaGateway;
    @Mock
    private EmisionProcesoGateway procesoGateway;

    @InjectMocks
    private EmisionChequeraService service;

    @Test
    void emitirSobreUnaSerieExistentePreservaBecaHpumYReseteaEnviado() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(1L)
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .lectivoId(38)
                .arancelTipoId(3)
                .alternativaId(2)
                .cursoId(7)
                .enviado((byte) 1)
                .hpum((byte) 5)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .build();

        BorradorChequera borrador = BorradorChequera.builder()
                .borradorId(1L)
                .estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .facultadId(5)
                .lectivoId(38)
                .tipoChequeraId(2)
                .arancelTipoId(3)
                .alternativaId(2)
                .cursoId(7)
                .chequeraSerieId(10L)
                .fecha(OffsetDateTime.parse("2026-03-05T00:00:00-03:00"))
                .hpum((byte) 5)
                .becaPorcentaje(new BigDecimal("0.30"))
                .becaResolucion("RES-2026-001")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(77L)
                .cuotas(List.of(BorradorCuota.builder()
                        .productoId(3).alternativaId(2).cuotaId(1)
                        .mes(3).anio(2026)
                        .importe1Original(new BigDecimal("3000.00"))
                        .importe1Borrador(new BigDecimal("2100.00"))
                        .build()))
                .build();
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(new BigDecimal("0.30"), serie.getBecaPorcentaje());
        assertEquals("RES-2026-001", serie.getBecaResolucion());
        assertEquals(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"), serie.getBecaFecha());
        assertEquals(77L, serie.getBecaUserId());
        assertEquals((byte) 5, serie.getHpum());
        assertEquals((byte) 0, serie.getEnviado());
        assertEquals(2, serie.getTipoImpresionId());
    }

    @Test
    void emitirUnaSerieExistenteNoConsultaLaDeuda() {
        SerieEmision serie = serieConBeca();
        BorradorChequera borrador = borradorAbierto();
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        verify(personaGateway, never()).deuda(any(), any());
    }

    @Test
    void resuelveElChequeraCuotaIdExistenteCuandoElBorradorLoPerdio() {
        SerieEmision serie = serieConBeca();
        BorradorChequera borrador = borradorAbierto();
        prepararStubs(serie, borrador);
        CuotaEmision existente = CuotaEmision.builder()
                .chequeraCuotaId(999L)
                .facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .productoId(3).alternativaId(2).cuotaId(1)
                .build();
        when(cuotaGateway.cuotasByChequera(5, 2, 10L)).thenReturn(List.of(existente));

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CuotaEmision>> captor = ArgumentCaptor.forClass(List.class);
        verify(cuotaGateway).guardar(captor.capture());
        assertEquals(999L, captor.getValue().get(0).getChequeraCuotaId());
    }

    @Test
    void noEscribeUnIdNumericoEnUsuarioIdPorqueLaColumnaEsUnLoginConFk() {
        SerieEmision serie = serieConBeca();
        BorradorChequera borrador = borradorAbierto();
        borrador.setUsuarioId("5");
        prepararStubs(serie, borrador);
        when(personaGateway.loginDisponible("5")).thenReturn(null);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(null, serie.getUsuarioId());
    }

    @Test
    void usaElLoginDelOperadorCuandoLoTraeLaSolicitud() {
        SerieEmision serie = serieConBeca();
        BorradorChequera borrador = borradorAbierto();
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).usuarioLogin("edgardo").build(), null);

        assertEquals("edgardo", serie.getUsuarioId());
    }

    @Test
    void noEmiteSinTipoDeArancelCuandoLaChequeraEsNueva() {
        BorradorChequera borrador = borradorAbierto();
        borrador.setArancelTipoId(0);
        borrador.setChequeraSerieId(null);
        when(borradorEmisionService.cargarAbierto(1L)).thenReturn(borrador);
        when(catalogoGateway.findTipoChequera(2))
                .thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());

        EmisionException exception = assertThrows(EmisionException.class,
                () -> service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null));

        assertEquals(ReglasEmision.SIN_ARANCEL_TIPO, exception.getCodigo());
        verify(serieGateway, never()).actualizar(any());
    }

    @Test
    void heredaElArancelDeLaSerieCuandoElBorradorNoLoTre() {
        SerieEmision serie = SerieEmision.builder()
                .chequeraId(1L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(9).alternativaId(2).cursoId(7)
                .becaPorcentaje(new BigDecimal("0.30")).hpum((byte) 5)
                .build();
        BorradorChequera borrador = borradorAbierto();
        borrador.setArancelTipoId(0);
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(9, serie.getArancelTipoId());
        assertEquals(9, borrador.getArancelTipoId());
    }

    @Test
    void emiteConCursoCeroCuandoLaSerieYLaInscripcionNoInformanCurso() {
        SerieEmision serie = serieConBeca();
        serie.setCursoId(0);
        BorradorChequera borrador = borradorAbierto();
        borrador.setCursoId(0);
        prepararStubs(serie, borrador);
        when(personaGateway.cursoInscripcion(5, new BigDecimal("49024730"), 1, 38)).thenReturn(null);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(0, serie.getCursoId());
    }

    @Test
    void conservaElCursoDeLaSerieCuandoElBorradorLoTieneEnCero() {
        SerieEmision serie = serieConBeca();
        serie.setCursoId(4);
        BorradorChequera borrador = borradorAbierto();
        borrador.setCursoId(0);
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(4, serie.getCursoId());
        verify(personaGateway, never()).cursoInscripcion(any(), any(), any(), any());
    }

    @Test
    void usaElCursoDeLaInscripcionCuandoNiLaSerieNiElBorradorLoTienen() {
        SerieEmision serie = serieConBeca();
        serie.setCursoId(0);
        BorradorChequera borrador = borradorAbierto();
        borrador.setCursoId(0);
        prepararStubs(serie, borrador);
        when(personaGateway.cursoInscripcion(5, new BigDecimal("49024730"), 1, 38)).thenReturn(3);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(3, serie.getCursoId());
    }

    @Test
    void persisteLaAlternativaElegidaEnLaSerieAntesDeEmitir() {
        SerieEmision serie = serieConBeca();
        serie.setAlternativaId(1);
        BorradorChequera borrador = borradorAbierto();
        borrador.setAlternativaId(2);
        prepararStubs(serie, borrador);

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false)
                .alternativaConfirmada(true).build(), null);

        assertEquals(2, serie.getAlternativaId());
        verify(serieGateway).actualizar(serie);
    }

    @Test
    void rechazaLaEmisionSiElOperadorNoConfirmaLaAlternativa() {
        SerieEmision serie = serieConBeca();
        BorradorChequera borrador = borradorAbierto();
        when(borradorEmisionService.cargarAbierto(1L)).thenReturn(borrador);
        when(catalogoGateway.findTipoChequera(2))
                .thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(catalogoGateway.findArancelTipo(any())).thenAnswer(invocation -> Optional.of(
                ArancelTipoEmision.builder().arancelTipoId(invocation.getArgument(0)).build()));

        EmisionException exception = assertThrows(EmisionException.class,
                () -> service.emitir(1L, SolicitudEmision.builder()
                        .forzarNueva(false)
                        .alternativaConfirmada(false)
                        .build(), null));

        assertEquals(ReglasEmision.ALTERNATIVA_NO_CONFIRMADA, exception.getCodigo());
        verify(serieGateway, never()).actualizar(any());
    }

    @Test
    void emiteConCursoCeroSiLaFacultadNoResponde() {
        SerieEmision serie = serieConBeca();
        serie.setCursoId(0);
        BorradorChequera borrador = borradorAbierto();
        borrador.setCursoId(0);
        prepararStubs(serie, borrador);
        when(personaGateway.cursoInscripcion(5, new BigDecimal("49024730"), 1, 38))
                .thenThrow(new RuntimeException("timeout"));

        service.emitir(1L, SolicitudEmision.builder().forzarNueva(false).alternativaConfirmada(true).build(), null);

        assertEquals(0, serie.getCursoId());
    }

    @Test
    void emiteUnaChequeraNuevaConObservacionesVaciaYCursoCero() {
        BorradorChequera borrador = borradorAbierto();
        borrador.setChequeraSerieId(null);
        borrador.setCursoId(null);
        when(borradorEmisionService.cargarAbierto(1L)).thenReturn(borrador);
        when(catalogoGateway.findTipoChequera(2))
                .thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(catalogoGateway.findArancelTipo(any())).thenAnswer(invocation -> Optional.of(
                ArancelTipoEmision.builder().arancelTipoId(invocation.getArgument(0)).build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());
        when(numeradorChequeraPort.siguienteNumero(5, 2)).thenReturn(17345L);
        when(serieGateway.crear(any())).thenAnswer(invocation -> {
            SerieEmision nueva = invocation.getArgument(0);
            nueva.setChequeraId(1L);
            return nueva;
        });
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(cuotaGateway.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(procesoGateway.totalesLectivo(any(), any(), any())).thenReturn(List.of());
        when(procesoGateway.alternativasLectivo(any(), any(), any())).thenReturn(List.of());
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.emitir(1L, SolicitudEmision.builder().usuarioLogin("tester")
                .alternativaConfirmada(true).build(), null);

        ArgumentCaptor<SerieEmision> captor = ArgumentCaptor.forClass(SerieEmision.class);
        verify(serieGateway).crear(captor.capture());
        SerieEmision nueva = captor.getValue();
        assertEquals(17345L, nueva.getChequeraSerieId());
        assertEquals("", nueva.getObservaciones());
        assertEquals(0, nueva.getCursoId());
        verify(numeradorChequeraPort).siguienteNumero(5, 2);
    }

    @Test
    void insertaTotalesYAlternativasAntesDeLasCuotasEnUnaSerieNueva() {
        BorradorChequera borrador = borradorAbierto();
        borrador.setChequeraSerieId(null);
        when(borradorEmisionService.cargarAbierto(1L)).thenReturn(borrador);
        when(catalogoGateway.findTipoChequera(2))
                .thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(catalogoGateway.findArancelTipo(any())).thenAnswer(invocation -> Optional.of(
                ArancelTipoEmision.builder().arancelTipoId(invocation.getArgument(0)).build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of());
        when(numeradorChequeraPort.siguienteNumero(5, 2)).thenReturn(17345L);
        when(serieGateway.crear(any())).thenAnswer(invocation -> {
            SerieEmision nueva = invocation.getArgument(0);
            nueva.setChequeraId(1L);
            return nueva;
        });
        when(procesoGateway.totalesLectivo(5, 38, 2)).thenReturn(List.of(
                new EmisionProcesoGateway.TotalLectivo(3, new BigDecimal("3000.00"))));
        when(procesoGateway.alternativasLectivo(5, 38, 2)).thenReturn(List.of(
                new EmisionProcesoGateway.AlternativaLectivo(3, 2, "Arancel", 1)));
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(cuotaGateway.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.emitir(1L, SolicitudEmision.builder().usuarioLogin("tester")
                .alternativaConfirmada(true).build(), null);

        InOrder orden = inOrder(procesoGateway, cuotaGateway);
        orden.verify(procesoGateway).guardarTotales(eq(5), eq(2), eq(17345L), any());
        orden.verify(procesoGateway).guardarAlternativas(eq(5), eq(2), eq(17345L), any());
        orden.verify(cuotaGateway).guardar(any());
    }

    private void prepararStubs(SerieEmision serie, BorradorChequera borrador) {
        when(borradorEmisionService.cargarAbierto(1L)).thenReturn(borrador);
        when(catalogoGateway.findTipoChequera(2))
                .thenReturn(Optional.of(TipoChequeraEmision.builder().tipoChequeraId(2).nombre("Cuota").geograficaId(1).build()));
        when(catalogoGateway.findArancelTipo(any())).thenAnswer(invocation -> Optional.of(
                ArancelTipoEmision.builder().arancelTipoId(invocation.getArgument(0)).build()));
        when(serieGateway.seriesByPersonaLectivo(any(), any(), any())).thenReturn(List.of(serie));
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(serieGateway.actualizar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());
        when(cuotaGateway.guardar(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(procesoGateway.totalesLectivo(any(), any(), any())).thenReturn(List.of());
        when(procesoGateway.alternativasLectivo(any(), any(), any())).thenReturn(List.of());
        when(borradorRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static SerieEmision serieConBeca() {
        return SerieEmision.builder()
                .chequeraId(1L).facultadId(5).tipoChequeraId(2).chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730")).documentoId(1).lectivoId(38)
                .arancelTipoId(3).alternativaId(2).cursoId(7)
                .becaPorcentaje(new BigDecimal("0.30")).hpum((byte) 5)
                .build();
    }

    private static BorradorChequera borradorAbierto() {
        return BorradorChequera.builder()
                .borradorId(1L).estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730")).documentoId(1)
                .facultadId(5).lectivoId(38).tipoChequeraId(2)
                .arancelTipoId(3).alternativaId(2).cursoId(7).chequeraSerieId(10L)
                .becaPorcentaje(new BigDecimal("0.30")).hpum((byte) 5)
                .cuotas(List.of(BorradorCuota.builder()
                        .productoId(3).alternativaId(2).cuotaId(1)
                        .mes(3).anio(2026)
                        .importe1Original(new BigDecimal("3000.00"))
                        .importe1Borrador(new BigDecimal("2100.00"))
                        .build()))
                .build();
    }
}

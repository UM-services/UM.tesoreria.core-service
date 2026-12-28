package um.tesoreria.core.hexagonal.chequera.emision.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CrearBorradorData;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FiltroIncompletas;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.FuenteCompletado;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.IncompletasJobTarea;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.IncompletasTareaEstado;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.LectivoCuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ResultadoIncompleta;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieIncompletaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.BorradorChequeraRepository;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionProcesoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionSerieGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompletarChequerasIncompletasServiceTest {

    @Mock
    private EmisionSerieGateway serieGateway;
    @Mock
    private EmisionBajaGateway bajaGateway;
    @Mock
    private EmisionCuotaGateway cuotaGateway;
    @Mock
    private EmisionCatalogoGateway catalogoGateway;
    @Mock
    private EmisionProcesoGateway procesoGateway;
    @Mock
    private BorradorEmisionService borradorEmisionService;
    @Mock
    private BorradorChequeraRepository borradorRepository;
    @Mock
    private EmisionChequeraService emisionChequeraService;

    @InjectMocks
    private CompletarChequerasIncompletasService service;

    @Test
    void seleccionarExcluyeEnviadasYBajasYOrdenaElPadron() {
        SerieIncompletaEmision primera = incompleta(1L, 0, "Pérez", "Ana");
        SerieIncompletaEmision enviada = incompleta(2L, 1, "Gómez", "Luis");
        SerieIncompletaEmision deBaja = incompleta(3L, 0, "Ruiz", "Eva");
        when(serieGateway.incompletas(38, 5, 1, 2))
                .thenReturn(List.of(primera, enviada, deBaja));
        when(bajaGateway.chequeraIdsConBaja(any())).thenReturn(Set.of(3L));

        List<IncompletasJobTarea> tareas = service.seleccionar(filtro(true, null));

        assertEquals(1, tareas.size());
        assertEquals(1L, tareas.get(0).getChequeraId());
        assertEquals("Pérez, Ana", tareas.get(0).getPersonaNombre());
    }

    @Test
    void seleccionarRespetaLaListaExplicitaDeChequeras() {
        when(serieGateway.incompletas(38, 5, 1, 2))
                .thenReturn(List.of(incompleta(1L, 0, "Pérez", "Ana"),
                        incompleta(2L, 0, "Gómez", "Luis")));
        when(bajaGateway.chequeraIdsConBaja(any())).thenReturn(Set.of());

        List<IncompletasJobTarea> tareas = service.seleccionar(filtro(false, List.of(2L)));

        assertEquals(1, tareas.size());
        assertEquals(2L, tareas.get(0).getChequeraId());
    }

    @Test
    void omiteSeriesTotalmentePagadas() {
        when(serieGateway.serieByChequeraId(100L)).thenReturn(serie());
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(cuotaGateway.cuotasBySerieAlternativa(5, 2, 10L, 1))
                .thenReturn(List.of(CuotaEmision.builder().pagado((byte) 1).build()));

        ResultadoIncompleta resultado = service.prepararBorrador(tarea(100L), "tester");

        assertEquals("PAGADA", resultado.getCodigo());
        verify(borradorEmisionService, never()).crearBorrador(any(), any());
    }

    @Test
    void omiteSeriesSinDisenoDeCuotas() {
        when(serieGateway.serieByChequeraId(100L)).thenReturn(serie());
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(cuotaGateway.cuotasBySerieAlternativa(5, 2, 10L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(5, 38, 2)).thenReturn(List.of());

        assertEquals("SIN_DISENO", service.prepararBorrador(tarea(100L), "tester").getCodigo());
    }

    @Test
    void creaElBorradorConLosDatosDeLaSerie() {
        SerieEmision serie = serie();
        when(serieGateway.serieByChequeraId(100L)).thenReturn(serie);
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(cuotaGateway.cuotasBySerieAlternativa(5, 2, 10L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(5, 38, 2))
                .thenReturn(List.of(LectivoCuotaEmision.builder().productoId(3).cuotaId(1).build()));
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(Optional.empty());
        when(borradorEmisionService.crearBorrador(any(), eq("operador")))
                .thenReturn(BorradorChequera.builder().borradorId(77L).build());

        ResultadoIncompleta resultado = service.prepararBorrador(tarea(100L), "operador");

        assertEquals(IncompletasTareaEstado.BORRADOR_CREADO, resultado.getEstado());
        assertEquals(77L, resultado.getBorradorId());
        ArgumentCaptor<CrearBorradorData> captor = ArgumentCaptor.forClass(CrearBorradorData.class);
        verify(borradorEmisionService).crearBorrador(captor.capture(), eq("operador"));
        CrearBorradorData datos = captor.getValue();
        assertEquals(new BigDecimal("0.25"), datos.getBecaPorcentaje());
        assertEquals("RES-2026-007", datos.getBecaResolucion());
        assertEquals((byte) 5, datos.getHpum());
        assertEquals(3, datos.getArancelTipoId());
        assertEquals(7, datos.getCursoId());
        assertEquals(FuenteCompletado.PLANTILLA, datos.getFuente());
        assertEquals(false, datos.getCalculaBeca());
    }

    @Test
    void reutilizaElBorradorAbiertoYLoCompleta() {
        when(serieGateway.serieByChequeraId(100L)).thenReturn(serie());
        when(bajaGateway.findDatosByUnique(5, 2, 10L)).thenReturn(Optional.empty());
        when(cuotaGateway.cuotasBySerieAlternativa(5, 2, 10L, 1)).thenReturn(List.of());
        when(catalogoGateway.diseno(5, 38, 2))
                .thenReturn(List.of(LectivoCuotaEmision.builder().productoId(3).cuotaId(1).build()));
        BorradorChequera abierto = BorradorChequera.builder()
                .borradorId(55L)
                .estado(EstadoBorrador.ABIERTO)
                .becaPorcentaje(new BigDecimal("0.25"))
                .becaResolucion("RES-2026-007")
                .hpum((byte) 5)
                .version(3)
                .build();
        when(borradorRepository.findAbiertoBySerie(5, 2, 10L)).thenReturn(Optional.of(abierto));
        when(borradorEmisionService.actualizarBorrador(eq(55L), any())).thenReturn(abierto);
        when(borradorEmisionService.completarBorrador(55L, FuenteCompletado.PLANTILLA)).thenReturn(abierto);

        ResultadoIncompleta resultado = service.prepararBorrador(tarea(100L), "operador");

        assertEquals(IncompletasTareaEstado.BORRADOR_REUTILIZADO, resultado.getEstado());
        assertEquals(55L, resultado.getBorradorId());
        verify(borradorEmisionService).actualizarBorrador(eq(55L), any());
        verify(borradorEmisionService, never()).crearBorrador(any(), any());
    }

    @Test
    void emiteElBorradorAbiertoYExtiendeElDebito() {
        BorradorChequera borrador = BorradorChequera.builder()
                .borradorId(55L)
                .estado(EstadoBorrador.ABIERTO)
                .version(2)
                .build();
        when(borradorEmisionService.cargar(55L)).thenReturn(borrador);
        when(emisionChequeraService.emitir(eq(55L), any(), eq(null)))
                .thenReturn(um.tesoreria.core.hexagonal.chequera.emision.domain.model.ResultadoEmision.builder()
                        .chequeraSerieId(10L)
                        .build());

        ResultadoIncompleta resultado = service.emitir(tareaConBorrador(100L, 55L), null);

        assertEquals(IncompletasTareaEstado.EMITIDA, resultado.getEstado());
        verify(procesoGateway).extenderDebito(5, 2, 10L);
    }

    @Test
    void noEmiteUnBorradorQueYaNoEstaAbierto() {
        when(borradorEmisionService.cargar(55L)).thenReturn(BorradorChequera.builder()
                .borradorId(55L)
                .estado(EstadoBorrador.EMITIDO)
                .build());

        ResultadoIncompleta resultado = service.emitir(tareaConBorrador(100L, 55L), null);

        assertEquals("BORRADOR_NO_ABIERTO", resultado.getCodigo());
        verify(emisionChequeraService, never()).emitir(any(), any(), any());
    }

    private static FiltroIncompletas filtro(boolean soloNoEnviadas, List<Long> chequeraIds) {
        return FiltroIncompletas.builder()
                .lectivoId(38).facultadId(5).geograficaId(1).claseChequeraId(2)
                .soloNoEnviadas(soloNoEnviadas)
                .chequeraIds(chequeraIds)
                .build();
    }

    private static SerieIncompletaEmision incompleta(Long chequeraId, int enviado, String apellido, String nombre) {
        return new SerieIncompletaEmision(chequeraId, 5, 2, 10L, new BigDecimal("49024730"), 1,
                enviado, apellido, nombre);
    }

    private static SerieEmision serie() {
        return SerieEmision.builder()
                .chequeraId(100L)
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .lectivoId(38)
                .arancelTipoId(3)
                .alternativaId(1)
                .cursoId(7)
                .hpum((byte) 5)
                .becaPorcentaje(new BigDecimal("0.25"))
                .becaResolucion("RES-2026-007")
                .becaFecha(OffsetDateTime.parse("2026-03-01T00:00:00-03:00"))
                .becaUserId(9L)
                .build();
    }

    private static IncompletasJobTarea tarea(Long chequeraId) {
        return IncompletasJobTarea.builder().chequeraId(chequeraId).facultadId(5).tipoChequeraId(2)
                .chequeraSerieId(10L).build();
    }

    private static IncompletasJobTarea tareaConBorrador(Long chequeraId, Long borradorId) {
        IncompletasJobTarea tarea = tarea(chequeraId);
        tarea.setBorradorId(borradorId);
        return tarea;
    }
}

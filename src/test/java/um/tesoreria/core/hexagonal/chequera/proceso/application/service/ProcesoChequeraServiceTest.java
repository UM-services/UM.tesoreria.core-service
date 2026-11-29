package um.tesoreria.core.hexagonal.chequera.proceso.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;
import um.tesoreria.core.hexagonal.chequera.alcance.application.AlcanceLockService;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionBorradoresUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioMasivoUseCase;
import um.tesoreria.core.hexagonal.chequera.proceso.application.exception.ProcesoException;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.FiltroProceso;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ParAlcance;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoChequera;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.out.ProcesoChequeraRepository;
import um.tesoreria.core.hexagonal.usuarios.usuario.application.service.UsuarioService;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcesoChequeraServiceTest {

    @Mock
    private ProcesoChequeraRepository repository;
    @Mock
    private AlcanceLockService lockService;
    @Mock
    private GeneracionBorradoresUseCase generacion;
    @Mock
    private EnvioMasivoUseCase envio;
    @Mock
    private UsuarioService usuarioService;

    private ProcesoChequeraService service;

    @BeforeEach
    void setUp() {
        service = new ProcesoChequeraService(repository, lockService, generacion, envio, usuarioService,
                TransactionOperations.withoutTransaction());
    }

    private static FiltroProceso filtro(Integer clase) {
        return FiltroProceso.builder()
                .lectivoId(37)
                .pares(List.of(new ParAlcance(5, 1), new ParAlcance(2, 5)))
                .claseChequeraId(clase)
                .soloNoEnviadas(true)
                .build();
    }

    @Test
    void creaUnProcesoPorCadaPar() {
        AtomicLong ids = new AtomicLong();
        when(repository.create(any())).thenAnswer(invocation -> {
            ProcesoChequera proceso = invocation.getArgument(0);
            proceso.setProcesoId(ids.incrementAndGet());
            return proceso;
        });

        List<ProcesoChequera> creados = service.iniciar(filtro(null), 9L);

        assertEquals(2, creados.size());
        assertEquals(ProcesoEstado.PENDIENTE, creados.get(0).getEstado());
        verify(lockService, times(2)).tomar(any(), eq(AlcanceLock.TIPO_PROCESO), any(), any());
        verify(repository, times(2)).create(any());
    }

    @Test
    void rechazaUnaClaseQueElEnvioNoPublica() {
        ProcesoException exception = assertThrows(ProcesoException.class,
                () -> service.iniciar(filtro(7), 9L));

        assertEquals(ProcesoChequeraService.PROCESO_CLASE_NO_ENVIABLE, exception.getCodigo());
    }

    @Test
    void rechazaUnAlcanceOcupado() {
        when(lockService.ocupado(any())).thenReturn(Optional.of(AlcanceLock.builder()
                .tipo(AlcanceLock.TIPO_ENVIO).build()));

        ProcesoException exception = assertThrows(ProcesoException.class,
                () -> service.iniciar(filtro(null), 9L));

        assertEquals(ProcesoChequeraService.PROCESO_ALCANCE_EN_CURSO, exception.getCodigo());
    }

    @Test
    void noReanudaUnProcesoEnCurso() {
        when(repository.findByProcesoId(1L)).thenReturn(Optional.of(ProcesoChequera.builder()
                .procesoId(1L)
                .estado(ProcesoEstado.EMITIENDO)
                .build()));

        ProcesoException exception = assertThrows(ProcesoException.class,
                () -> service.reanudar(1L, 9L));

        assertEquals(ProcesoChequeraService.PROCESO_NO_REANUDABLE, exception.getCodigo());
    }
}

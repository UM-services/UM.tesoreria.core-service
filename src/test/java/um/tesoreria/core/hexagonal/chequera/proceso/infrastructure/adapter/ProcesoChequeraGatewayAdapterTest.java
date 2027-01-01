package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in.AlcanceLockUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.GeneracionProcesoUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioProcesoUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.model.Usuario;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcesoChequeraGatewayAdapterTest {

    @Mock private AlcanceLockUseCase alcanceLockUseCase;
    @Mock private GeneracionProcesoUseCase generacionProcesoUseCase;
    @Mock private EnvioProcesoUseCase envioProcesoUseCase;
    @Mock private GetUsuarioByIdUseCase getUsuarioByIdUseCase;

    private ProcesoChequeraGatewayAdapter adapter() {
        return new ProcesoChequeraGatewayAdapter(alcanceLockUseCase, generacionProcesoUseCase,
                envioProcesoUseCase, getUsuarioByIdUseCase);
    }

    @Test
    void mapeaLocksYDelegaEmisionEnvioYUsuario() {
        var alcance = new AlcanceLockUseCase.Alcance(37, 5, 1);
        when(alcanceLockUseCase.ocupado(alcance)).thenReturn(Optional.of(
                new AlcanceLockUseCase.Lock(37, 5, 1, "PROCESO", 10L, "usuario")));
        when(alcanceLockUseCase.todos()).thenReturn(List.of(
                new AlcanceLockUseCase.Lock(37, 5, 1, "ENVIO", 11L, "otro")));
        when(generacionProcesoUseCase.iniciarEmisionDirectaInterna(
                new GeneracionProcesoUseCase.Filtro(37, 5, 1, null, true, true, false)))
                .thenReturn(new GeneracionProcesoUseCase.Resultado(
                        new GeneracionProcesoUseCase.Job(20L, "PENDIENTE", 4, 0, 0, 0, null), null, null));
        when(envioProcesoUseCase.iniciarInterno(
                new EnvioProcesoUseCase.Filtro("MAILING", 37, 5, 1, true, false)))
                .thenReturn(new EnvioProcesoUseCase.Resultado(null, "ENVIO_SIN_TAREAS", "sin tareas"));
        when(getUsuarioByIdUseCase.getUsuarioById(9L)).thenReturn(Optional.of(
                Usuario.builder().userId(9L).login("usuario").build()));

        assertThat(adapter().ocupado(37, 5, 1)).get().extracting("tipo").isEqualTo("PROCESO");
        assertThat(adapter().todos()).singleElement().extracting("tipo").isEqualTo("ENVIO");
        assertThat(adapter().iniciarEmision(37, 5, 1, null, true, true, false).jobId()).isEqualTo(20L);
        assertThat(adapter().iniciarEnvio("MAILING", 37, 5, 1, true, false).errorCodigo())
                .isEqualTo("ENVIO_SIN_TAREAS");
        assertThat(adapter().findUsuarioLogin(9L)).contains("usuario");
        adapter().tomar(37, 5, 1, "PROCESO", 10L, "usuario");
        adapter().liberar(37, 5, 1);
        verify(alcanceLockUseCase).tomar(alcance, "PROCESO", 10L, "usuario");
        verify(alcanceLockUseCase).liberar(alcance);
    }
}

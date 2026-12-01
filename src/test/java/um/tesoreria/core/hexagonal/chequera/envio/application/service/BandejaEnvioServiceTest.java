package um.tesoreria.core.hexagonal.chequera.envio.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaEstado;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaFiltro;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaPagina;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioBandejaResumen;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioBandejaReader;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BandejaEnvioServiceTest {

    @Mock
    private EnvioBandejaReader reader;

    @InjectMocks
    private BandejaEnvioService service;

    @Test
    void delegaElResumenConElLectivoYLosFiltros() {
        var esperado = new EnvioBandejaResumen(37, 2, 1, 10, 7, 3, 1, 0, 0, null, null, null);
        when(reader.resumen(37, 2, 1)).thenReturn(List.of(esperado));

        var resultado = service.resumen(37, 2, 1);

        assertThat(resultado).containsExactly(esperado);
        verify(reader).resumen(37, 2, 1);
    }

    @Test
    void exigeLectivoEnElResumen() {
        assertThatThrownBy(() -> service.resumen(null, 2, 1))
                .isInstanceOf(EnvioException.class)
                .hasMessageContaining("lectivo");
    }

    @Test
    void acotaElTamanioDePaginaYNormalizaLaPagina() {
        when(reader.items(any())).thenAnswer(invocation -> {
            EnvioBandejaFiltro filtro = invocation.getArgument(0);
            return EnvioBandejaPagina.vacia(filtro.getPage(), filtro.getSize());
        });

        var filtro = EnvioBandejaFiltro.builder()
                .lectivoId(37)
                .estado(EnvioBandejaEstado.PENDIENTE)
                .page(-3)
                .size(5_000)
                .build();

        var pagina = service.items(filtro);

        assertThat(pagina.page()).isZero();
        assertThat(pagina.size()).isEqualTo(100);
        verify(reader).items(filtro);
    }

    @Test
    void usaElTamanioPorDefectoCuandoNoSeIndica() {
        when(reader.items(any())).thenAnswer(invocation -> {
            EnvioBandejaFiltro filtro = invocation.getArgument(0);
            return EnvioBandejaPagina.vacia(filtro.getPage(), filtro.getSize());
        });

        var pagina = service.items(EnvioBandejaFiltro.builder().lectivoId(37).build());

        assertThat(pagina.size()).isEqualTo(25);
    }

    @Test
    void exigeLectivoEnElDetalle() {
        var filtro = EnvioBandejaFiltro.builder().build();

        assertThatThrownBy(() -> service.items(filtro))
                .isInstanceOf(EnvioException.class)
                .hasMessageContaining("lectivo");
    }
}

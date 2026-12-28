package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CursoCargoContratadoException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CursoCargoContratadoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CursoCargoContratadoServiceTest {

    @Mock
    private CursoCargoContratadoRepository repository;

    @InjectMocks
    private CursoCargoContratadoService service;

    @Test
    void lecturasYAltaDeleganEnElPuertoOutbound() {
        var cargo = CursoCargoContratado.builder().cursoCargoContratadoId(1L).cursoId(301L).build();
        when(repository.findAllByPersonaIdAndDocumentoIdAndAnhoAndMes(new BigDecimal("1001"), 1, 2026, 9))
                .thenReturn(List.of(cargo));
        when(repository.findAllByCursoIdAndAnhoAndMes(301L, 2026, 9)).thenReturn(List.of(cargo));
        when(repository.findAllByCursoIdAndContratoId(301L, 7L)).thenReturn(List.of(cargo));
        when(repository.findAllByAnhoAndMes(2026, 9)).thenReturn(List.of(cargo));
        when(repository.findByCursoCargoContratadoId(1L)).thenReturn(Optional.of(cargo));
        when(repository.save(cargo)).thenReturn(cargo);

        assertThat(service.findAllByPersona(new BigDecimal("1001"), 1, 2026, 9)).containsExactly(cargo);
        assertThat(service.findAllByCurso(301L, 2026, 9)).containsExactly(cargo);
        assertThat(service.findAllByCursoIdAndContratoId(301L, 7L)).containsExactly(cargo);
        assertThat(service.findAllByPeriodo(2026, 9)).containsExactly(cargo);
        assertThat(service.findByCursoCargo(1L)).isSameAs(cargo);
        assertThat(service.add(cargo)).isSameAs(cargo);
    }

    @Test
    void updateCopiaLosCamposSobreElExistenteSinCambiarIdentidad() {
        var existente = CursoCargoContratado.builder().cursoCargoContratadoId(1L).cursoId(301L)
                .anho(2026).mes(9).contratoId(7L).acreditado((byte) 0).build();
        var cambio = CursoCargoContratado.builder().cursoId(302L).anho(2026).mes(10).contratoId(8L)
                .personaId(new BigDecimal("2002")).documentoId(2).cargoTipoId(3)
                .horasSemanales(new BigDecimal("4.0")).horasTotales(new BigDecimal("8.0"))
                .designacionTipoId(4).categoriaId(5).cursoCargoNovedadId(6L).acreditado((byte) 1).build();
        when(repository.findByCursoCargoContratadoId(1L)).thenReturn(Optional.of(existente));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CursoCargoContratado resultado = service.update(cambio, 1L);

        assertThat(resultado.getCursoCargoContratadoId()).isEqualTo(1L);
        assertThat(resultado.getCursoId()).isEqualTo(302L);
        assertThat(resultado.getMes()).isEqualTo(10);
        assertThat(resultado.getContratoId()).isEqualTo(8L);
        assertThat(resultado.getPersonaId()).isEqualByComparingTo("2002");
        assertThat(resultado.getCargoTipoId()).isEqualTo(3);
        assertThat(resultado.getHorasSemanales()).isEqualByComparingTo("4.0");
        assertThat(resultado.getHorasTotales()).isEqualByComparingTo("8.0");
        assertThat(resultado.getDesignacionTipoId()).isEqualTo(4);
        assertThat(resultado.getCategoriaId()).isEqualTo(5);
        assertThat(resultado.getCursoCargoNovedadId()).isEqualTo(6L);
        assertThat(resultado.getAcreditado()).isEqualTo((byte) 1);
    }

    @Test
    void updateYFindLanzanLaExcepcionLocalCuandoNoExiste() {
        when(repository.findByCursoCargoContratadoId(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findByCursoCargo(99L))
                .isInstanceOf(CursoCargoContratadoException.class)
                .hasMessage("Cannot find CursoCargoContratado 99");
        assertThatThrownBy(() -> service.update(CursoCargoContratado.builder().build(), 99L))
                .isInstanceOf(CursoCargoContratadoException.class)
                .hasMessage("Cannot find CursoCargoContratado 99");
    }

    @Test
    void eliminaYComponeGetAllCargosByPersona() {
        var cargo = CursoCargoContratado.builder().cursoCargoContratadoId(1L).build();
        when(repository.findAllByContrato(7L, 2026, 9, new BigDecimal("1001"), 1))
                .thenReturn(List.of(cargo));
        when(repository.saveAll(List.of(cargo))).thenReturn(List.of(cargo));

        assertThat(service.getAllCargosByPersona(7L, 2026, 9, new BigDecimal("1001"), 1))
                .containsExactly(cargo);
        service.saveAll(List.of(cargo));
        service.delete(1L);
        service.deleteAllByCursoIdAndContratoId(301L, 7L);
        service.deleteByContratoAndPeriodo(7L, 2026, 9);

        verify(repository).saveAll(List.of(cargo));
        verify(repository).deleteByCursoCargoContratadoId(1L);
        verify(repository).deleteAllByCursoIdAndContratoId(301L, 7L);
        verify(repository).deleteAllByContratoIdAndAnhoAndMes(7L, 2026, 9);
    }
}

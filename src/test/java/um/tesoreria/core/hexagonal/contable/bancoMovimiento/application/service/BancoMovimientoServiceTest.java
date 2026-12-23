package um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.exception.BancoMovimientoException;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.model.BancoMovimiento;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.CreateBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.DeleteBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetBancoMovimientoByValorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.GetLastBancoMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.in.UpdateBancoMovimientoUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BancoMovimientoServiceTest {
    @Mock CreateBancoMovimientoUseCase create;
    @Mock GetLastBancoMovimientoUseCase getLast;
    @Mock GetBancoMovimientoByValorMovimientoIdUseCase getByValor;
    @Mock UpdateBancoMovimientoUseCase update;
    @Mock DeleteBancoMovimientoUseCase delete;

    BancoMovimientoService service() {
        return new BancoMovimientoService(create, getLast, getByValor, update, delete);
    }

    static BancoMovimiento movimiento(Long id, long orden) {
        return new BancoMovimiento(id, 8L, OffsetDateTime.parse("2026-06-30T00:00:00Z"), orden, "Cheque",
                "1", "concepto", BigDecimal.TEN, BigDecimal.ONE, (byte) 0, null, (byte) 0, null, 0, 5L);
    }

    @Test
    void nextOrdenSigueAlUltimoDeLaFechaYEmpiezaEnUno() {
        OffsetDateTime fecha = OffsetDateTime.parse("2026-06-30T00:00:00Z");
        when(getLast.getLastBancoMovimiento(8L, fecha)).thenReturn(Optional.of(movimiento(1L, 7L)));
        assertThat(service().nextOrden(8L, fecha)).isEqualTo(8L);

        when(getLast.getLastBancoMovimiento(8L, fecha)).thenReturn(Optional.empty());
        assertThat(service().nextOrden(8L, fecha)).isEqualTo(1L);
    }

    @Test
    void altaBusquedaActualizacionYBorradosDeleganEnSusCasosDeUso() {
        BancoMovimiento movimiento = movimiento(null, 1L);
        when(create.createBancoMovimiento(movimiento)).thenReturn(movimiento(10L, 1L));
        when(getByValor.getBancoMovimientoByValorMovimientoId(5L)).thenReturn(Optional.of(movimiento));
        when(update.updateBancoMovimiento(10L, movimiento)).thenReturn(movimiento);
        when(getByValor.getBancoMovimientoByValorMovimientoId(99L)).thenReturn(Optional.empty());

        assertThat(service().add(movimiento)).isEqualTo(movimiento(10L, 1L));
        assertThat(service().findByValorMovimientoId(5L)).isSameAs(movimiento);
        assertThat(service().update(movimiento, 10L)).isSameAs(movimiento);
        assertThatThrownBy(() -> service().findByValorMovimientoId(99L))
                .isInstanceOf(BancoMovimientoException.class);

        service().deleteByBancoMovimientoId(10L);
        service().deleteAllByBancoMovimientoIdIn(List.of(10L, 11L));
        verify(delete).deleteByBancoMovimientoId(10L);
        verify(delete).deleteAllByBancoMovimientoIdIn(List.of(10L, 11L));
    }

    @Test
    void updateDeInexistenteFallaAntesDeGuardar() {
        var useCase = new um.tesoreria.core.hexagonal.contable.bancoMovimiento.application.usecases
                .UpdateBancoMovimientoUseCaseImpl(
                mockRepository());
        assertThatThrownBy(() -> useCase.updateBancoMovimiento(99L, movimiento(null, 1L)))
                .isInstanceOf(BancoMovimientoException.class);
    }

    private static um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out.BancoMovimientoRepository mockRepository() {
        var repository = org.mockito.Mockito.mock(
                um.tesoreria.core.hexagonal.contable.bancoMovimiento.domain.ports.out.BancoMovimientoRepository.class);
        when(repository.findByBancoMovimientoId(99L)).thenReturn(Optional.empty());
        return repository;
    }
}

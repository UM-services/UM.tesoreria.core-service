package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableResultado;
import um.tesoreria.core.hexagonal.contable.asiento.domain.ports.in.ReservarOrdenContableUseCase;
import um.tesoreria.core.hexagonal.contable.asiento.infrastructure.persistence.entity.AsientoEntity;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.application.exception.AsientoInflacionException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.model.CoeficienteInflacion;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.FindCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.SaveCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.UpdateEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.out.EjercicioRepository;
import um.tesoreria.core.model.view.CuentaMensual;
import um.tesoreria.core.service.view.CuentaMensualService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenerarAsientoInflacionServiceTest {

    private static final Integer EJERCICIO = 15;
    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2026, 5, 31, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock EjercicioRepository ejercicioRepository;
    @Mock UpdateEjercicioUseCase updateEjercicioUseCase;
    @Mock CuentaMensualService cuentaMensualService;
    @Mock FindCoeficienteInflacionUseCase findCoeficiente;
    @Mock SaveCoeficienteInflacionUseCase saveCoeficiente;
    @Mock CuentaMovimientoService cuentaMovimientoService;
    @Mock ReservarOrdenContableUseCase reservarOrdenContable;
    @Mock AsientoService asientoService;

    GenerarAsientoInflacionService service;

    @BeforeEach
    void preparar() {
        service = new GenerarAsientoInflacionService(ejercicioRepository, updateEjercicioUseCase,
                cuentaMensualService, findCoeficiente, saveCoeficiente, cuentaMovimientoService,
                reservarOrdenContable, asientoService);
        lenient().when(asientoService.findByAsiento(any(), any()))
                .thenThrow(new AsientoException(FECHA, 77));
        lenient().when(cuentaMovimientoService.createCuentaMovimiento(any()))
                .thenAnswer(invocacion -> invocacion.getArgument(0));
        lenient().when(cuentaMensualService.findGastosByMes(any(), any())).thenReturn(List.of());
        lenient().when(cuentaMensualService.findIngresosByMes(any(), any())).thenReturn(List.of());
        lenient().when(cuentaMensualService.findBienesUsoByMes(any(), any())).thenReturn(List.of());
    }

    /** Ejercicio de marzo a mayo de 2026 con ambas órdenes contables ya reservadas. */
    private void ejercicioMarzoMayo() {
        ejercicio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 5, 31), (byte) 0, 77, 88);
    }

    private void ejercicio(LocalDate inicio, LocalDate fin, byte bloqueado, Integer ordenResultado,
                           Integer ordenBienesUso) {
        when(ejercicioRepository.findByEjercicioId(EJERCICIO)).thenReturn(Optional.of(
                Ejercicio.builder().ejercicioId(EJERCICIO).nombre("Ejercicio 2026")
                        .fechaInicio(inicio).fechaFinal(fin).bloqueado(bloqueado)
                        .ordenContableResultado(ordenResultado).ordenContableBienesUso(ordenBienesUso)
                        .build()));
    }

    private void coeficiente(int anho, int mes, String valor) {
        when(findCoeficiente.findByUnique(anho, mes)).thenReturn(CoeficienteInflacion.builder()
                .coeficienteinflacionId((long) mes).anho(anho).mes(mes).coeficiente(new BigDecimal(valor)).build());
    }

    private void sinCoeficiente(int anho, int mes) {
        when(findCoeficiente.findByUnique(anho, mes))
                .thenThrow(new CoeficienteInflacionNoEncontradoException(anho, mes));
    }

    private static CuentaMensual cuenta(String numero, int mes, String nombre, String debe, String haber) {
        return new CuentaMensual(new BigDecimal(numero), 2026, mes, nombre, new BigDecimal(debe),
                new BigDecimal(haber));
    }

    @Test
    void resultadoAcumulaPorCuentaYAplicaElSentidoDeCadaGrupo() {
        ejercicioMarzoMayo();
        coeficiente(2026, 3, "1.10");
        coeficiente(2026, 4, "1.20");
        sinCoeficiente(2026, 5);
        when(cuentaMensualService.findGastosByMes(2026, 3)).thenReturn(List.of(
                cuenta("40101020001", 3, "Sueldos", "1000", "0"),
                cuenta("40101020002", 3, "Ajuste ***", "500", "0"),
                cuenta("40101020003", 3, "Igual", "200", "200")));
        when(cuentaMensualService.findIngresosByMes(2026, 3)).thenReturn(List.of(
                cuenta("30101010001", 3, "Cuotas", "0", "2000")));
        when(cuentaMensualService.findGastosByMes(2026, 4)).thenReturn(List.of(
                cuenta("40101020001", 4, "Sueldos", "500", "0")));
        when(cuentaMensualService.findGastosByMes(2026, 5)).thenReturn(List.of(
                cuenta("40101020004", 5, "Luz", "999", "0")));

        AsientoContableResultado resultado = service.generar(EJERCICIO, VarianteInflacion.RESULTADO);

        ArgumentCaptor<CuentaMovimiento> captor = ArgumentCaptor.forClass(CuentaMovimiento.class);
        verify(cuentaMovimientoService, org.mockito.Mockito.times(2)).createCuentaMovimiento(captor.capture());
        // Sueldos: (0-1000)x0,10 + (0-500)x0,20 = -200 -> debita 200. Luz: mes sin coeficiente = 1 -> importe 0, no se crea.
        CuentaMovimiento sueldos = captor.getAllValues().get(0);
        assertThat(sueldos.getNumeroCuenta()).isEqualByComparingTo("40101020001");
        assertThat(sueldos.getDebita()).isEqualTo((byte) 1);
        assertThat(sueldos.getImporte()).isEqualByComparingTo("200");
        assertThat(sueldos.getItem()).isEqualTo(1);
        // Cuotas: (0-2000)x0,10 = -200 -> acredita 200.
        CuentaMovimiento cuotas = captor.getAllValues().get(1);
        assertThat(cuotas.getNumeroCuenta()).isEqualByComparingTo("30101010001");
        assertThat(cuotas.getDebita()).isEqualTo((byte) 0);
        assertThat(cuotas.getImporte()).isEqualByComparingTo("200");
        assertThat(cuotas.getItem()).isEqualTo(2);
        for (CuentaMovimiento movimiento : captor.getAllValues()) {
            assertThat(movimiento.getFechaContable()).isEqualTo(FECHA);
            assertThat(movimiento.getOrdenContable()).isEqualTo(77);
            assertThat(movimiento.getComprobanteId()).isEqualTo(1);
            assertThat(movimiento.getConcepto()).isEqualTo("Asiento Ajuste Inflacion");
        }

        assertThat(resultado.fecha()).isEqualTo(FECHA);
        assertThat(resultado.orden()).isEqualTo(77);
        assertThat(resultado.vinculo()).isEqualTo("Asiento Inflación");
        assertThat(resultado.lineas()).hasSize(2);
        assertThat(resultado.totalDebe()).isEqualByComparingTo("200");
        assertThat(resultado.totalHaber()).isEqualByComparingTo("200");
        assertThat(resultado.cuadra()).isTrue();
        verify(saveCoeficiente, never()).guardar(any(), any(), any());
        verify(cuentaMensualService, never()).findBienesUsoByMes(any(), any());
    }

    @Test
    void bienesUsoSoloLeeLasCuentasDeBienesDeUso() {
        ejercicio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), (byte) 0, 77, 88);
        coeficiente(2026, 3, "1.50");
        when(cuentaMensualService.findBienesUsoByMes(2026, 3)).thenReturn(List.of(
                cuenta("10401010001", 3, "Rodados", "1000", "0")));

        AsientoContableResultado resultado = service.generar(EJERCICIO, VarianteInflacion.BIENES_USO);

        ArgumentCaptor<CuentaMovimiento> captor = ArgumentCaptor.forClass(CuentaMovimiento.class);
        verify(cuentaMovimientoService).createCuentaMovimiento(captor.capture());
        assertThat(captor.getValue().getNumeroCuenta()).isEqualByComparingTo("10401010001");
        assertThat(captor.getValue().getDebita()).isEqualTo((byte) 1);
        assertThat(captor.getValue().getImporte()).isEqualByComparingTo("500");
        assertThat(captor.getValue().getOrdenContable()).isEqualTo(88);
        assertThat(resultado.orden()).isEqualTo(88);
        verify(cuentaMensualService, never()).findGastosByMes(any(), any());
        verify(cuentaMensualService, never()).findIngresosByMes(any(), any());
    }

    @Test
    void unCoeficienteEnCeroSeReescribeComoUnoYNoAjusta() {
        ejercicio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), (byte) 0, 77, 88);
        coeficiente(2026, 3, "0");
        when(cuentaMensualService.findBienesUsoByMes(2026, 3)).thenReturn(List.of(
                cuenta("10401010001", 3, "Rodados", "1000", "0")));

        AsientoContableResultado resultado = service.generar(EJERCICIO, VarianteInflacion.BIENES_USO);

        verify(saveCoeficiente).guardar(2026, 3, BigDecimal.ONE);
        verify(cuentaMovimientoService, never()).createCuentaMovimiento(any());
        assertThat(resultado.lineas()).isEmpty();
    }

    @Test
    void sinOrdenGuardadoReservaUnoYLoGuardaEnElEjercicio() {
        ejercicio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), (byte) 0, 0, 0);
        sinCoeficiente(2026, 3);
        when(reservarOrdenContable.reservar(OffsetDateTime.of(2026, 3, 31, 0, 0, 0, 0, ZoneOffset.UTC)))
                .thenReturn(55);

        AsientoContableResultado resultado = service.generar(EJERCICIO, VarianteInflacion.RESULTADO);

        ArgumentCaptor<Ejercicio> cambios = ArgumentCaptor.forClass(Ejercicio.class);
        verify(updateEjercicioUseCase).updateEjercicio(eq(EJERCICIO), cambios.capture());
        assertThat(cambios.getValue().getOrdenContableResultado()).isEqualTo(55);
        assertThat(cambios.getValue().getOrdenContableBienesUso()).isNull();
        assertThat(resultado.orden()).isEqualTo(55);
    }

    @Test
    void conOrdenGuardadoNoReservaNiActualizaElEjercicio() {
        ejercicioMarzoMayo();
        sinCoeficiente(2026, 3);
        sinCoeficiente(2026, 4);
        sinCoeficiente(2026, 5);

        service.generar(EJERCICIO, VarianteInflacion.RESULTADO);

        verifyNoInteractions(reservarOrdenContable, updateEjercicioUseCase);
    }

    @Test
    void regeneraBorrandoLasLineasYLaCabeceraAntesDeCrearLaNueva() {
        ejercicioMarzoMayo();
        sinCoeficiente(2026, 3);
        sinCoeficiente(2026, 4);
        sinCoeficiente(2026, 5);
        AsientoEntity existente = new AsientoEntity(9L, FECHA, 77, "Asiento Inflación", null, null, null, null);
        doReturn(existente).doThrow(new AsientoException(FECHA, 77)).when(asientoService).findByAsiento(FECHA, 77);

        service.generar(EJERCICIO, VarianteInflacion.RESULTADO);

        InOrder orden = inOrder(cuentaMovimientoService, asientoService);
        orden.verify(cuentaMovimientoService).deleteAsiento(FECHA, 77, 1);
        orden.verify(asientoService).deleteByAsientoId(9L);
        ArgumentCaptor<AsientoEntity> cabecera = ArgumentCaptor.forClass(AsientoEntity.class);
        orden.verify(asientoService).add(cabecera.capture());
        assertThat(cabecera.getValue().getVinculo()).isEqualTo("Asiento Inflación");
        assertThat(cabecera.getValue().getFecha()).isEqualTo(FECHA);
        assertThat(cabecera.getValue().getOrden()).isEqualTo(77);
    }

    @Test
    void unEjercicioBloqueadoNoGrabaNada() {
        ejercicio(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 5, 31), (byte) 1, 77, 88);

        assertThatThrownBy(() -> service.generar(EJERCICIO, VarianteInflacion.RESULTADO))
                .isInstanceOfSatisfying(AsientoInflacionException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(Codigo.EJERCICIO_BLOQUEADO));

        verifyNoInteractions(cuentaMovimientoService, saveCoeficiente, reservarOrdenContable, updateEjercicioUseCase);
        verify(asientoService, never()).add(any());
    }

    @Test
    void unEjercicioInexistenteResponde404() {
        when(ejercicioRepository.findByEjercicioId(EJERCICIO)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.generar(EJERCICIO, VarianteInflacion.BIENES_USO))
                .isInstanceOfSatisfying(AsientoInflacionException.class,
                        ex -> assertThat(ex.getCodigo()).isEqualTo(Codigo.EJERCICIO_INEXISTENTE));
    }

}
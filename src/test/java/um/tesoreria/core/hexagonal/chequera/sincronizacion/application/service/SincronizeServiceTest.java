package um.tesoreria.core.hexagonal.chequera.sincronizacion.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.CarreraFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.PlanFacultadData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionLdapData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.SincronizacionSerieData;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.ports.out.SincronizacionGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SincronizeServiceTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.parse("2026-12-01T00:00:00Z");

    @Mock
    private SincronizacionGateway gateway;

    @InjectMocks
    private SincronizeService service;

    @Test
    void institucionalActualizaEmailSoloSiExisteInfoLdap() {
        when(gateway.findSeriesByLectivoAndFacultad(37, 1)).thenReturn(List.of(
                new SincronizacionSerieData(new BigDecimal("100"), 2),
                new SincronizacionSerieData(new BigDecimal("200"), 3)));
        when(gateway.findInfoLdap(new BigDecimal("100")))
                .thenReturn(Optional.of(new SincronizacionLdapData("a@um.edu.ar")));
        when(gateway.findInfoLdap(new BigDecimal("200"))).thenReturn(Optional.empty());

        service.sincronizeInstitucional(37, 1);

        verify(gateway).actualizarEmailInstitucional(new BigDecimal("100"), 2, "a@um.edu.ar");
        verify(gateway, never()).actualizarEmailInstitucional(eq(new BigDecimal("200")), eq(3), any());
    }

    @Test
    void carreraAlumnoSinLegajoNoHaceNadaMas() {
        when(gateway.findLegajoFacultad(1, new BigDecimal("100"), 2)).thenReturn(Optional.empty());
        service.sincronizeCarreraAlumno(1, new BigDecimal("100"), 2);
        verifyNoMoreInteractions(gateway);
    }

    @Test
    void carreraAlumnoCreaPlanYCarreraYGuardaLegajo() {
        LegajoFacultadData legajo = new LegajoFacultadData(new BigDecimal("100"), 2, 1, null, 5, 77L,
                0, FECHA, 2, 3, "", (byte) 0);
        PlanFacultadData plan = new PlanFacultadData(1, 2, null, "Plan", FECHA, (byte) 1, null);
        CarreraFacultadData carrera = new CarreraFacultadData(1, 2, 3, null, "Carrera", "CAR",
                "Titulo", (byte) 1, "Res", (byte) 0, 1, 2, 3, (byte) 1);
        when(gateway.findLegajoFacultad(1, new BigDecimal("100"), 2)).thenReturn(Optional.of(legajo));
        when(gateway.findPlanFacultad(1, 2)).thenReturn(Optional.of(plan));
        when(gateway.findCarreraFacultad(1, 2, 3)).thenReturn(Optional.of(carrera));
        when(gateway.existsPlan(1, 2)).thenReturn(false);
        when(gateway.existsCarrera(1, 2, 3)).thenReturn(false);
        when(gateway.findLegajoInfo(1, new BigDecimal("100"), 2)).thenReturn(Optional.empty());

        service.sincronizeCarreraAlumno(1, new BigDecimal("100"), 2);

        verify(gateway).createPlan(plan);
        verify(gateway).createCarrera(carrera);
        verify(gateway).saveLegajo(null, new BigDecimal("100"), 2, 1, 77L, FECHA, null, 2, 3, 5, "", (byte) 0,
                (byte) 1);
    }

    @Test
    void carreraAlumnoNoPisaLegajoConMismoPlanYCarrera() {
        LegajoFacultadData legajo = new LegajoFacultadData(new BigDecimal("100"), 2, 1, 9L, 5, 77L,
                37, FECHA, 2, 3, "", (byte) 0);
        when(gateway.findLegajoFacultad(1, new BigDecimal("100"), 2)).thenReturn(Optional.of(legajo));
        when(gateway.findPlanFacultad(1, 2)).thenReturn(Optional.of(
                new PlanFacultadData(1, 2, null, "Plan", FECHA, (byte) 1, null)));
        when(gateway.findCarreraFacultad(1, 2, 3)).thenReturn(Optional.of(
                new CarreraFacultadData(1, 2, 3, null, "Carrera", "CAR", "Titulo", (byte) 1, "Res",
                        (byte) 0, 1, 2, 3, (byte) 1)));
        when(gateway.existsPlan(1, 2)).thenReturn(true);
        when(gateway.existsCarrera(1, 2, 3)).thenReturn(true);
        when(gateway.findLegajoInfo(1, new BigDecimal("100"), 2))
                .thenReturn(Optional.of(new um.tesoreria.core.hexagonal.chequera.sincronizacion.domain.model.LegajoInfoData(9L, 2, 3)));

        service.sincronizeCarreraAlumno(1, new BigDecimal("100"), 2);

        verify(gateway, never()).createPlan(any());
        verify(gateway, never()).createCarrera(any());
        verify(gateway, never()).saveLegajo(any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), org.mockito.ArgumentMatchers.anyByte(), org.mockito.ArgumentMatchers.anyByte());
    }

    @Test
    void carreraFacultadSoloCreaFaltantes() {
        when(gateway.findAllPlanFacultad(1)).thenReturn(List.of(
                new PlanFacultadData(1, 2, null, "Plan", FECHA, (byte) 1, null),
                new PlanFacultadData(1, 3, null, "Plan2", FECHA, (byte) 1, null)));
        when(gateway.findAllCarreraFacultad(1)).thenReturn(List.of(
                new CarreraFacultadData(1, 2, 3, null, "Carrera", "CAR", "Titulo", (byte) 1, "Res",
                        (byte) 0, 1, 2, 3, (byte) 1)));
        when(gateway.existsPlan(1, 2)).thenReturn(true);
        when(gateway.existsPlan(1, 3)).thenReturn(false);
        when(gateway.existsCarrera(1, 2, 3)).thenReturn(false);

        service.sincronizeCarrera(1);

        verify(gateway, never()).createPlan(new PlanFacultadData(1, 2, null, "Plan", FECHA, (byte) 1, null));
        verify(gateway).createPlan(new PlanFacultadData(1, 3, null, "Plan2", FECHA, (byte) 1, null));
        verify(gateway).createCarrera(any());
    }
}

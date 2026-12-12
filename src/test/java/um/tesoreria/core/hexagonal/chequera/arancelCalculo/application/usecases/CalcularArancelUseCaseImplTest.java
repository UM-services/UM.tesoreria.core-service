package um.tesoreria.core.hexagonal.chequera.arancelCalculo.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculo;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInput;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelInputMateria;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.CalcularArancelCommand;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.PeriodoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.TipoArancel;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.out.GuaraniArancelPort;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.model.ClaseChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.service.FacultadService;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.application.service.GuaraniUbicacionService;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.domain.model.GuaraniUbicacion;
import um.tesoreria.core.hexagonal.lectivo.application.service.LectivoService;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CalcularArancelUseCaseImplTest {

    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private TipoChequeraService tipoChequeraService;
    @Mock
    private FacultadService facultadService;
    @Mock
    private LectivoService lectivoService;
    @Mock
    private GuaraniUbicacionService guaraniUbicacionService;
    @Mock
    private GuaraniArancelPort guaraniArancelPort;

    @InjectMocks
    private CalcularArancelUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        var serie = ChequeraSerie.builder()
                .facultadId(5).tipoChequeraId(101).chequeraSerieId(1L)
                .personaId(new BigDecimal("48396723")).lectivoId(2027).geograficaId(1)
                .build();
        var clase = ClaseChequera.builder().claseChequeraId(1).grado((byte) 1).build();
        var tipo = TipoChequera.builder().tipoChequeraId(101).claseChequera(clase).build();
        var facultad = Facultad.builder().facultadId(5).guaraniResponsableAcademica(8).build();
        var lectivo = Lectivo.builder().lectivoId(2027)
                .fechaInicio(OffsetDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)).build();
        var ubicacion = GuaraniUbicacion.builder().ubicacion(1).geograficaId(1).build();

        when(chequeraSerieService.findByUnique(5, 101, 1L)).thenReturn(serie);
        when(tipoChequeraService.findByTipoChequeraId(101)).thenReturn(tipo);
        when(facultadService.findByFacultadId(5)).thenReturn(facultad);
        when(lectivoService.findByLectivoId(2027)).thenReturn(lectivo);
        when(guaraniUbicacionService.findAll()).thenReturn(List.of(ubicacion));
    }

    @Test
    void seisMateriasConTresCursadasEsCompleto() {
        var calculo = calcular(
                materias(3, 1, PeriodoArancel.PRIMER_SEMESTRE),
                plan(6, 1, PeriodoArancel.PRIMER_SEMESTRE));

        assertThat(calculo.getSemestre1().getCurso()).isEqualTo(1);
        assertThat(calculo.getSemestre1().getCantidad()).isEqualTo(6);
        assertThat(calculo.getSemestre1().getCursa()).isEqualTo(3);
        assertThat(calculo.getSemestre1().getLimite()).isEqualTo(3);
        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.COMPLETO);
    }

    @Test
    void seisMateriasConDosCursadasEsParcial() {
        var calculo = calcular(
                materias(2, 1, PeriodoArancel.PRIMER_SEMESTRE),
                plan(6, 1, PeriodoArancel.PRIMER_SEMESTRE));

        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.PARCIAL);
    }

    @Test
    void sieteMateriasConCuatroCursadasEsCompleto() {
        var calculo = calcular(
                materias(4, 1, PeriodoArancel.SEGUNDO_SEMESTRE),
                plan(7, 1, PeriodoArancel.SEGUNDO_SEMESTRE));

        assertThat(calculo.getSemestre2().getCantidad()).isEqualTo(7);
        assertThat(calculo.getSemestre2().getLimite()).isEqualTo(4);
        assertThat(calculo.getSemestre2().getTipo()).isEqualTo(TipoArancel.COMPLETO);
    }

    @Test
    void sieteMateriasConTresCursadasEsParcial() {
        var calculo = calcular(
                materias(3, 1, PeriodoArancel.SEGUNDO_SEMESTRE),
                plan(7, 1, PeriodoArancel.SEGUNDO_SEMESTRE));

        assertThat(calculo.getSemestre2().getTipo()).isEqualTo(TipoArancel.PARCIAL);
    }

    @Test
    void cadaSemestrePuedeUsarUnCursoDistinto() {
        var cursadas = new ArrayList<ArancelInputMateria>();
        cursadas.addAll(materias(3, 1, PeriodoArancel.PRIMER_SEMESTRE));
        cursadas.addAll(materias(4, 2, PeriodoArancel.SEGUNDO_SEMESTRE));
        var plan = new ArrayList<ArancelInputMateria>();
        plan.addAll(plan(6, 1, PeriodoArancel.PRIMER_SEMESTRE));
        plan.addAll(plan(7, 2, PeriodoArancel.SEGUNDO_SEMESTRE));

        var calculo = calcular(cursadas, plan);

        assertThat(calculo.getSemestre1().getCurso()).isEqualTo(1);
        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.COMPLETO);
        assertThat(calculo.getSemestre2().getCurso()).isEqualTo(2);
        assertThat(calculo.getSemestre2().getTipo()).isEqualTo(TipoArancel.COMPLETO);
    }

    @Test
    void lasAnualesCuentanEnAmbosSemestres() {
        var cursadas = new ArrayList<ArancelInputMateria>();
        cursadas.addAll(materias(1, 1, PeriodoArancel.ANUAL));
        cursadas.addAll(materias(2, 1, PeriodoArancel.PRIMER_SEMESTRE));
        var plan = new ArrayList<ArancelInputMateria>();
        plan.addAll(plan(1, 1, PeriodoArancel.ANUAL));
        plan.addAll(plan(2, 1, PeriodoArancel.PRIMER_SEMESTRE));

        var calculo = calcular(cursadas, plan);

        assertThat(calculo.getSemestre1().getCursa()).isEqualTo(3);
        assertThat(calculo.getSemestre1().getCantidad()).isEqualTo(3);
        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.COMPLETO);
        assertThat(calculo.getSemestre2().getCursa()).isEqualTo(1);
        assertThat(calculo.getSemestre2().getCantidad()).isEqualTo(1);
        assertThat(calculo.getSemestre2().getTipo()).isEqualTo(TipoArancel.COMPLETO);
    }

    @Test
    void sinDatosDevuelveSinDatos() {
        var calculo = calcular(List.of(), List.of());

        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.SIN_DATOS);
        assertThat(calculo.getSemestre2().getTipo()).isEqualTo(TipoArancel.SIN_DATOS);
        assertThat(calculo.getAdvertencias()).isNotEmpty();
    }

    @Test
    void periodoOtroNoSeContabiliza() {
        var cursadas = new ArrayList<ArancelInputMateria>();
        cursadas.addAll(materias(2, 1, PeriodoArancel.PRIMER_SEMESTRE));
        cursadas.add(new ArancelInputMateria("OTRO", "Otro", 1, PeriodoArancel.OTRO));

        var calculo = calcular(cursadas, plan(6, 1, PeriodoArancel.PRIMER_SEMESTRE));

        assertThat(calculo.getSemestre1().getCursa()).isEqualTo(2);
        assertThat(calculo.getSemestre1().getTipo()).isEqualTo(TipoArancel.PARCIAL);
    }

    private ArancelCalculo calcular(List<ArancelInputMateria> cursadas, List<ArancelInputMateria> plan) {
        when(guaraniArancelPort.getInput(anyString(), anyInt(), any(), any(), isNull()))
                .thenReturn(new ArancelInput(215, cursadas, plan, List.of()));
        return useCase.calcular(new CalcularArancelCommand(5, 101, 1L));
    }

    private List<ArancelInputMateria> materias(int cantidad, int anioPlan, PeriodoArancel periodo) {
        List<ArancelInputMateria> materias = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            materias.add(new ArancelInputMateria("C" + i, "Cursada " + i, anioPlan, periodo));
        }
        return materias;
    }

    private List<ArancelInputMateria> plan(int cantidad, int anioPlan, PeriodoArancel periodo) {
        List<ArancelInputMateria> materias = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            materias.add(new ArancelInputMateria(periodo.name() + "-P" + i,
                    "Plan " + i, anioPlan, periodo));
        }
        return materias;
    }
}

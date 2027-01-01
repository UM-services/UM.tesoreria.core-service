package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.EstadoMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.FuenteMaterias;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.PeriodoCursada;
import um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model.MateriasEstado;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.pendienteInfo.domain.model.InscripcionMaterias;
import um.tesoreria.core.hexagonal.extern.facultad.pendienteInfo.domain.model.MateriaCursada;
import um.tesoreria.core.hexagonal.extern.facultad.pendienteInfo.domain.ports.in.FindInscripcionMateriasUseCase;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.model.InscripcionMateriasGuarani;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.model.MateriaCursadaGuarani;
import um.tesoreria.core.hexagonal.extern.guarani.cursada.domain.ports.in.FindInscripcionesGuaraniUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MateriasInscriptasGatewayAdapterTest {

    @Mock GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    @Mock FindInscripcionMateriasUseCase findInscripcionMateriasUseCase;
    @Mock GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock GetLectivoByIdUseCase getLectivoByIdUseCase;
    @Mock FindInscripcionesGuaraniUseCase findInscripcionesGuaraniUseCase;
    @InjectMocks MateriasInscriptasGatewayAdapter adapter;

    @Test
    void mapeaLasFuentesSiumYGuarani() {
        when(getChequeraSerieByUniqueUseCase.getByUnique(1, 2, 12345L))
                .thenReturn(Optional.of(ChequeraSerie.builder().facultadId(1).tipoChequeraId(2)
                        .chequeraSerieId(12345L).lectivoId(37).geograficaId(4)
                        .personaId(new BigDecimal("30123456")).documentoId(2).build()));
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(2)).thenReturn(Optional.of(TipoChequera.builder()
                .tipoChequeraId(2).claseChequera(TipoChequeraClase.builder().grado((byte) 1).build()).build()));
        when(findInscripcionMateriasUseCase.findByAlumno(1, 37, 4, new BigDecimal("30123456"), 2))
                .thenReturn(Optional.of(new InscripcionMaterias(5, "Plan", "Carrera", "obs",
                        List.of(new MateriaCursada(1, 9, "A", "Materia", 5, 0)))));
        when(getFacultadByIdUseCase.getById(1)).thenReturn(Optional.of(Facultad.builder().facultadId(1)
                .guaraniResponsableAcademica(12).build()));
        when(getLectivoByIdUseCase.getLectivoById(37)).thenReturn(Optional.of(Lectivo.builder()
                .lectivoId(37).fechaInicio(OffsetDateTime.of(2026, 3, 15, 0, 0, 0, 0, ZoneOffset.UTC)).build()));
        when(findInscripcionesGuaraniUseCase.findByDocumentoAndAnioAcademico("30123456", 2026, 12))
                .thenReturn(List.of(new InscripcionMateriasGuarani(10, 1, "Propuesta", 2,
                        List.of(new MateriaCursadaGuarani("ACT", "Actividad", 1, "ANUAL", 1)))));

        var serie = adapter.findSerieByUnique(1, 2, 12345L).orElseThrow();
        var tipo = adapter.findTipoChequera(2).orElseThrow();
        var sium = adapter.findInscripcionSium(1, 37, 4, new BigDecimal("30123456"), 2).orElseThrow();
        var facultad = adapter.findFacultad(1).orElseThrow();
        var lectivo = adapter.findLectivo(37).orElseThrow();
        var guarani = adapter.findInscripcionesGuarani("30123456", 2026, 12);

        assertThat(serie.personaId()).isEqualByComparingTo("30123456");
        assertThat(tipo.grado()).isEqualTo((byte) 1);
        assertThat(sium.plan()).isEqualTo("Plan");
        assertThat(sium.materias()).singleElement().satisfies(m -> assertThat(m.periodo()).isEqualTo(0));
        assertThat(facultad.guaraniResponsableAcademica()).isEqualTo(12);
        assertThat(lectivo.fechaInicio().getYear()).isEqualTo(2026);
        assertThat(guarani).singleElement().satisfies(i -> {
            assertThat(i.planVersion()).isEqualTo(1);
            assertThat(i.materias()).singleElement().satisfies(m -> assertThat(m.periodo()).isEqualTo("ANUAL"));
        });
    }
}

package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.domain.model.GuaraniUbicacion;
import um.tesoreria.core.hexagonal.guarani.guaraniUbicacion.domain.ports.in.GetAllGuaraniUbicacionesUseCase;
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
class ArancelCalculoGatewayAdapterTest {

    @Mock GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    @Mock GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock GetLectivoByIdUseCase getLectivoByIdUseCase;
    @Mock GetAllGuaraniUbicacionesUseCase getAllGuaraniUbicacionesUseCase;
    @InjectMocks ArancelCalculoGatewayAdapter adapter;

    @Test
    void mapeaLosDatosNecesariosDelCalculo() {
        when(getChequeraSerieByUniqueUseCase.getByUnique(5, 101, 1L))
                .thenReturn(Optional.of(ChequeraSerie.builder().facultadId(5).tipoChequeraId(101)
                        .chequeraSerieId(1L).personaId(new BigDecimal("48396723")).lectivoId(2027)
                        .geograficaId(1).build()));
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(101))
                .thenReturn(Optional.of(TipoChequera.builder().tipoChequeraId(101)
                        .claseChequera(TipoChequeraClase.builder().grado((byte) 1).build()).build()));
        when(getFacultadByIdUseCase.getById(5)).thenReturn(Optional.of(Facultad.builder().facultadId(5)
                .guaraniResponsableAcademica(8).build()));
        when(getLectivoByIdUseCase.getLectivoById(2027)).thenReturn(Optional.of(Lectivo.builder()
                .lectivoId(2027).fechaInicio(OffsetDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC)).build()));
        when(getAllGuaraniUbicacionesUseCase.getAll()).thenReturn(List.of(GuaraniUbicacion.builder()
                .ubicacion(1).geograficaId(1).build()));

        var serie = adapter.findSerieByUnique(5, 101, 1L).orElseThrow();
        var tipo = adapter.findTipoChequera(101).orElseThrow();
        var facultad = adapter.findFacultad(5).orElseThrow();
        var lectivo = adapter.findLectivo(2027).orElseThrow();
        var ubicaciones = adapter.findAllGuaraniUbicaciones();

        assertThat(serie.personaId()).isEqualByComparingTo("48396723");
        assertThat(tipo.grado()).isEqualTo((byte) 1);
        assertThat(facultad.guaraniResponsableAcademica()).isEqualTo(8);
        assertThat(lectivo.fechaInicio().getYear()).isEqualTo(2027);
        assertThat(ubicaciones).singleElement().satisfies(u -> assertThat(u.ubicacion()).isEqualTo(1));
    }
}

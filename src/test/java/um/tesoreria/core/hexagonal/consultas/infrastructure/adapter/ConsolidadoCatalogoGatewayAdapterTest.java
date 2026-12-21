package um.tesoreria.core.hexagonal.consultas.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.model.Facultad;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.model.Lectivo;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetAllLectivosUseCase;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsolidadoCatalogoGatewayAdapterTest {

    @Test
    void armaLosMapasDeNombresYUsaVacioCuandoElNombreEsNulo() {
        GetAllFacultadesUseCase facultades = mock(GetAllFacultadesUseCase.class);
        GetAllLectivosUseCase lectivos = mock(GetAllLectivosUseCase.class);
        GetAllTipoChequeraUseCase tipos = mock(GetAllTipoChequeraUseCase.class);
        GetAllGeograficasUseCase geograficas = mock(GetAllGeograficasUseCase.class);
        when(facultades.getAll()).thenReturn(List.of(
                Facultad.builder().facultadId(14).nombre("Ingeniería").build(),
                Facultad.builder().facultadId(2).nombre(null).build()));
        when(lectivos.getAllLectivos()).thenReturn(List.of(
                Lectivo.builder().lectivoId(37).nombre("2026").build()));
        when(tipos.getAllTipoChequera()).thenReturn(List.of(
                TipoChequera.builder().tipoChequeraId(38).nombre("Grado").build()));
        when(geograficas.getAllGeograficas()).thenReturn(List.of(
                new Geografica(1, "Central", (byte) 0)));

        var adapter = new ConsolidadoCatalogoGatewayAdapter(facultades, lectivos, tipos, geograficas);

        assertThat(adapter.facultadesNombres()).isEqualTo(Map.of(14, "Ingeniería", 2, ""));
        assertThat(adapter.lectivosNombres()).isEqualTo(Map.of(37, "2026"));
        assertThat(adapter.tiposChequeraNombres()).isEqualTo(Map.of(38, "Grado"));
        assertThat(adapter.geograficasNombres()).isEqualTo(Map.of(1, "Central"));
    }

}

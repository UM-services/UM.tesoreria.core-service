package um.tesoreria.core.hexagonal.consultas.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadEntity;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.entity.GeograficaEntity;
import um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.entity.LectivoEntity;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.tesoreria.core.kotlin.model.view.ChequeraCuotaDeuda;
import um.tesoreria.core.repository.view.ChequeraCuotaDeudaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DeudoresPeriodoUseCaseImplTest {

    private final ChequeraCuotaDeudaRepository repository = mock(ChequeraCuotaDeudaRepository.class);
    private final DeudoresPeriodoUseCaseImpl useCase = new DeudoresPeriodoUseCaseImpl(repository);

    // protects=el modo resumen agrupa por chequera y suma importes, mientras el detalle lista cada cuota;
    // fails_when=mezcla modos, pierde el total o no agrupa por chequera.
    @Test
    void generaDetalleYResumenDelPeriodo() {
        when(repository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan(
                eq(1), eq(1), eq(2026), eq((byte) 0), eq((byte) 0), eq(BigDecimal.ZERO)))
                .thenReturn(List.of(cuota(1000), cuota(2000)));

        var detalle = useCase.generar(2026, 1, 1, true);
        var resumen = useCase.generar(2026, 1, 1, false);

        assertThat(detalle.getColumnas()).hasSize(10);
        assertThat(detalle.getFilas()).hasSize(3);
        assertThat(detalle.getFilas().get(2).get(0)).isEqualTo("TOTAL");
        assertThat(detalle.getFilas().get(2).get(9)).isEqualTo(BigDecimal.valueOf(3000));

        assertThat(resumen.getColumnas()).hasSize(9);
        assertThat(resumen.getFilas()).hasSize(2);
        assertThat(resumen.getFilas().get(0).get(7)).isEqualTo(2);
        assertThat(resumen.getFilas().get(0).get(8)).isEqualTo(BigDecimal.valueOf(3000));
        assertThat(resumen.getFilas().get(1).get(0)).isEqualTo("TOTAL");
    }

    private ChequeraCuotaDeuda cuota(int importe) {
        var persona = PersonaEntity.builder()
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .apellido("Pérez")
                .nombre("Ana")
                .build();
        var geografica = new GeograficaEntity();
        geografica.setGeograficaId(1);
        geografica.setNombre("Sede 1");
        var serie = ChequeraSerieEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(1L)
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .lectivoId(1)
                .geograficaId(1)
                .persona(persona)
                .facultad(FacultadEntity.builder().facultadId(14).nombre("Facultad").build())
                .tipoChequera(TipoChequeraEntity.builder().tipoChequeraId(38).nombre("Tipo").build())
                .lectivo(LectivoEntity.builder().lectivoId(1).nombre("Lectivo").build())
                .geografica(geografica)
                .build();
        var cuota = new ChequeraCuotaDeuda();
        cuota.setFacultadId(14);
        cuota.setTipoChequeraId(38);
        cuota.setChequeraSerieId(1L);
        cuota.setMes(1);
        cuota.setAnho(2026);
        cuota.setVencimiento1(OffsetDateTime.parse("2026-01-10T10:00:00-03:00"));
        cuota.setImporte1(BigDecimal.valueOf(importe));
        cuota.setChequeraSerie(serie);
        return cuota;
    }
}

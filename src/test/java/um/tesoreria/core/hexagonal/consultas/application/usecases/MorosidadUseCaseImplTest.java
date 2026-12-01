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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MorosidadUseCaseImplTest {

    private final ChequeraCuotaDeudaRepository repository = mock(ChequeraCuotaDeudaRepository.class);
    private final MorosidadUseCaseImpl useCase = new MorosidadUseCaseImpl(repository);

    // protects=la morosidad lista cuotas vencidas con datos de la persona y totaliza el importe;
    // fails_when=pierde columnas, no filtra por el período o no suma la deuda.
    @Test
    void generaLaMorosidadMensualConTotal() {
        when(repository
                .findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        eq(14), eq(1), eq(1), eq(2026), eq((byte) 0), eq((byte) 0), any(OffsetDateTime.class),
                        eq(BigDecimal.ZERO)))
                .thenReturn(List.of(cuota()));

        var reporte = useCase.mensual(14, 1, 2026, 1, 30);

        assertThat(reporte.getColumnas()).hasSize(11);
        assertThat(reporte.getFilas()).hasSize(2);
        assertThat(reporte.getFilas().get(0).get(0)).isEqualTo("Facultad");
        assertThat(reporte.getFilas().get(0).get(5)).isEqualTo("Pérez, Ana");
        assertThat(reporte.getFilas().get(0).get(9)).isEqualTo(60L);
        assertThat(reporte.getFilas().get(1).get(0)).isEqualTo("TOTAL");
        assertThat(reporte.getFilas().get(1).get(10)).isEqualTo(BigDecimal.valueOf(1000));
    }

    private ChequeraCuotaDeuda cuota() {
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
        cuota.setChequeraSerieId(1L);
        cuota.setFacultadId(14);
        cuota.setTipoChequeraId(38);
        cuota.setMes(1);
        cuota.setAnho(2026);
        cuota.setVencimiento1(OffsetDateTime.now().minusDays(60));
        cuota.setImporte1(BigDecimal.valueOf(1000));
        cuota.setChequeraSerie(serie);
        return cuota;
    }
}

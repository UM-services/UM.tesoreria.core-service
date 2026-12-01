package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieDeudor;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FindDeudoresDetalleUseCaseImplTest {

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final PersonaKeyService personaKeyService = mock(PersonaKeyService.class);

    private final FindDeudoresDetalleUseCaseImpl useCase =
            new FindDeudoresDetalleUseCaseImpl(chequeraSerieService, chequeraCuotaService, personaKeyService);

    // protects=el detalle de deudores suma sólo cuotas vencidas impagas de la sede y exige el mínimo de cuotas;
    // fails_when=lista chequeras sin deuda, ignora la sede o no cruza los datos de la persona.
    @Test
    void listaDeudoresConCuotasEImporteYFiltraPorMinimo() {
        when(chequeraSerieService.findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(1, 14, 1))
                .thenReturn(List.of(serie(1L, 101L), serie(2L, 102L)));
        when(chequeraCuotaService.findAllDebidasByFacultadAndLectivoAndGeografica(eq(14), anyInt(), eq(1), eq(1),
                any(OffsetDateTime.class)))
                .thenReturn(List.of(cuota(101L, "100.00"), cuota(101L, "200.00")));
        when(personaKeyService.findAllByUnifiedIn(anyList(), anyList()))
                .thenReturn(List.of(persona("1.1", "Pérez", "Ana")));

        var deudores = useCase.findDeudores(14, 1, 1, 1, 0);

        assertThat(deudores).hasSize(1);
        assertThat(deudores.get(0).getPersonaKey()).isNull();
        assertThat(deudores.get(0).getApellidoNombre()).isEqualTo("Pérez, Ana");
        assertThat(deudores.get(0).getCuotasDeuda()).isEqualTo(2);
        assertThat(deudores.get(0).getImporteDeuda()).isEqualByComparingTo("300.00");
        assertThat(deudores.get(0).getChequeraSerieId()).isEqualTo(1L);
    }

    @Test
    void devuelveVacioSiNoAlcanzaElMinimoDeCuotas() {
        when(chequeraSerieService.findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(1, 14, 1))
                .thenReturn(List.of(serie(1L, 101L)));
        when(chequeraCuotaService.findAllDebidasByFacultadAndLectivoAndGeografica(eq(14), anyInt(), eq(1), eq(1),
                any(OffsetDateTime.class)))
                .thenReturn(List.of(cuota(101L, "100.00")));

        assertThat(useCase.findDeudores(14, 1, 1, 2, 0)).isEmpty();
    }

    @Test
    void devuelveVacioSiElTipoNoCoincide() {
        when(chequeraSerieService.findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(1, 14, 1))
                .thenReturn(List.of(serie(1L, 101L)));
        when(chequeraCuotaService.findAllDebidasByFacultadAndLectivoAndGeografica(eq(14), anyInt(), eq(1), eq(1),
                any(OffsetDateTime.class)))
                .thenReturn(List.of());

        assertThat(useCase.findDeudores(14, 1, 1, 1, 99)).isEmpty();
    }

    private ChequeraSerieDeudor serie(Long chequeraSerieId, Long chequeraId) {
        return ChequeraSerieDeudor.builder()
                .chequeraId(chequeraId)
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(chequeraSerieId)
                .personaId(BigDecimal.valueOf(chequeraSerieId))
                .documentoId(chequeraSerieId.intValue())
                .lectivoId(1)
                .geograficaId(1)
                .build();
    }

    private ChequeraCuota cuota(Long chequeraId, String importe) {
        return ChequeraCuota.builder()
                .chequeraId(chequeraId)
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(1L)
                .importe1(new BigDecimal(importe))
                .build();
    }

    private PersonaKey persona(String unified, String apellido, String nombre) {
        return PersonaKey.builder()
                .unified(unified)
                .personaId(BigDecimal.ONE)
                .documentoId(1)
                .apellido(apellido)
                .nombre(nombre)
                .build();
    }

}

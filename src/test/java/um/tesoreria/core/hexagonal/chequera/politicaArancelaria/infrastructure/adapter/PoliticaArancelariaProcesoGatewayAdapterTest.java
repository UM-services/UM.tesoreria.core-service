package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindCuotaKeysBySeriesUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.in.FindSeriesConBorradorAbiertoUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContextoMercadoPago;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.ActualizarContextosMercadoPagoPoliticaUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByNumeroUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PoliticaArancelariaProcesoGatewayAdapterTest {

    private final GetPersonasByNumeroUseCase getPersonasByNumero = mock(GetPersonasByNumeroUseCase.class);
    private final FindCuotaKeysBySeriesUseCase findCuotaKeys = mock(FindCuotaKeysBySeriesUseCase.class);
    private final BajaConsultaUseCase bajaConsulta = mock(BajaConsultaUseCase.class);
    private final FindSeriesConBorradorAbiertoUseCase findBorrador = mock(FindSeriesConBorradorAbiertoUseCase.class);
    private final ActualizarContextosMercadoPagoPoliticaUseCase actualizarContextos =
            mock(ActualizarContextosMercadoPagoPoliticaUseCase.class);
    private final PoliticaArancelariaProcesoGatewayAdapter adapter = new PoliticaArancelariaProcesoGatewayAdapter(
            getPersonasByNumero, findCuotaKeys, bajaConsulta, findBorrador, actualizarContextos);

    @Test
    void resuelveDocumentosCuotasBajasYBorradores() {
        when(getPersonasByNumero.findAllByNumeroDocumento(new BigDecimal("111"))).thenReturn(List.of(
                Persona.builder().documentoId(1).build(), Persona.builder().documentoId(1).build(),
                Persona.builder().documentoId(null).build(), Persona.builder().documentoId(2).build()));
        when(findCuotaKeys.findCuotaKeysBySeries(14, 38, List.of(5L))).thenReturn(Set.of("14.38.5.2.1.1"));
        when(bajaConsulta.findAllResumenByChequeraIdIn(List.of(100L)))
                .thenReturn(List.of(new BajaConsultaUseCase.BajaResumen(1L, 100L,
                        OffsetDateTime.parse("2026-01-01T00:00:00Z"))));
        when(bajaConsulta.findDatosByUnique(14, 38, 5L)).thenReturn(java.util.Optional.empty());
        when(findBorrador.findSeriesConBorradorAbierto(14, Set.of(5L))).thenReturn(Set.of(5L));

        assertThat(adapter.findDocumentosPorPersona(new BigDecimal("111"))).containsExactly(1, 2);
        assertThat(adapter.findCuotaKeysBySeries(14, 38, List.of(5L))).containsExactly("14.38.5.2.1.1");
        assertThat(adapter.findChequeraIdsConBaja(List.of(100L))).containsExactly(100L);
        assertThat(adapter.findChequeraIdsConBaja(List.of())).isEmpty();
        assertThat(adapter.tieneBaja(14, 38, 5L)).isFalse();
        assertThat(adapter.findSeriesConBorradorAbierto(14, Set.of(5L))).containsExactly(5L);
    }

    @Test
    void reenviaLosContextosDeMercadoPagoComoPrimitivos() {
        when(actualizarContextos.marcarActivosPendientes(List.of(1L))).thenReturn(Set.of(1L));
        var contexto = PoliticaArancelariaContextoMercadoPago.builder().chequeraCuotaId(1L)
                .fechaVencimiento(OffsetDateTime.parse("2026-12-17T00:00:00Z"))
                .importe(new BigDecimal("150")).changed((byte) 1).activo((byte) 1).build();

        assertThat(adapter.marcarContextosPendientes(List.of(1L))).containsExactly(1L);
        adapter.guardarContextosPendientes(List.of(contexto));

        ArgumentCaptor<List<ActualizarContextosMercadoPagoPoliticaUseCase.Solicitud>> captor =
                ArgumentCaptor.forClass(List.class);
        verify(actualizarContextos).guardarPendientes(captor.capture());
        assertThat(captor.getValue()).singleElement().satisfies(solicitud -> {
            assertThat(solicitud.chequeraCuotaId()).isEqualTo(1L);
            assertThat(solicitud.importe()).isEqualByComparingTo("150");
        });
        verify(actualizarContextos).marcarActivosPendientes(List.of(1L));
    }
}

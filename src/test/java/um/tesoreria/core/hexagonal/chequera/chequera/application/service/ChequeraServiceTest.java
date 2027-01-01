package um.tesoreria.core.hexagonal.chequera.chequera.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ArancelTipoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieDetalleData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DebitoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DomicilioData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.FacultadData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.GeograficaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LectivoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.MercadoPagoContextData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.PersonaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.TipoChequeraData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.ChequeraGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraServiceTest {

    @Mock
    private ChequeraGateway gateway;
    @InjectMocks
    private ChequeraService service;

    @Test
    void deleteByChequeraBorraLasFilasYMarcaControlYEliminada() {
        var serie = serie();
        when(gateway.findSerieByUnique(5, 2, 10L)).thenReturn(serie);
        when(gateway.existsEliminada(5, 2, 10L)).thenReturn(false);

        service.deleteByChequera(5, 2, 10L, "usuario");

        verify(gateway).deleteAsientosByChequera(5, 2, 10L);
        verify(gateway).deletePagosByChequera(5, 2, 10L);
        verify(gateway).deleteCuotas(5, 2, 10L);
        verify(gateway).deleteAlternativas(5, 2, 10L);
        verify(gateway).deleteTotales(5, 2, 10L);
        verify(gateway).deleteSerie(5, 2, 10L);
        verify(gateway).markControlEliminada(5, 2, 10L);
        verify(gateway).registerEliminada(any());
    }

    @Test
    void deleteByChequeraNoDuplicaElHistorialSiYaEstabaEliminada() {
        when(gateway.findSerieByUnique(5, 2, 10L)).thenReturn(serie());
        when(gateway.existsEliminada(5, 2, 10L)).thenReturn(true);

        service.deleteByChequera(5, 2, 10L, "usuario");

        verify(gateway).markControlEliminada(5, 2, 10L);
        verify(gateway, never()).registerEliminada(any());
    }

    @Test
    void extendDebitoAgregaSoloLasCuotasFuturasAusentes() {
        var serie = serie();
        var last = DebitoData.builder().debitoTipoId(1).cbu("cbu").numeroTarjeta("tarjeta")
                .observaciones("obs").build();
        when(gateway.findSerieByUnique(5, 2, 10L)).thenReturn(serie);
        when(gateway.findLastDebito(5, 2, 10L, 1)).thenReturn(Optional.of(last));
        when(gateway.findDebitosByAlternativa(5, 2, 10L, 1, 1)).thenReturn(List.of());
        when(gateway.findCuotas(5, 2, 10L, 1)).thenReturn(List.of(
                cuota(1, new BigDecimal("100"), OffsetDateTime.now(ZoneOffset.UTC).plusDays(5)),
                cuota(2, new BigDecimal("100"), OffsetDateTime.now(ZoneOffset.UTC).minusDays(1)),
                cuota(3, BigDecimal.ZERO, OffsetDateTime.now(ZoneOffset.UTC).plusDays(5))));

        service.extendDebito(5, 2, 10L);

        verify(gateway).addDebito(eq(5), eq(2), eq(10L), eq(100L), eq(1), eq(1), eq(1), any(),
                eq(1), eq("cbu"), eq("tarjeta"), eq("obs"));
    }

    @Test
    void extendDebitoNoHaceNadaSiElUltimoDebitoEstaDeBaja() {
        when(gateway.findSerieByUnique(5, 2, 10L)).thenReturn(serie());
        when(gateway.findLastDebito(5, 2, 10L, 1)).thenReturn(Optional.of(DebitoData.builder()
                .fechaBaja(OffsetDateTime.now(ZoneOffset.UTC)).build()));

        service.extendDebito(5, 2, 10L);

        verify(gateway, never()).findCuotas(any(), any(), any(), any());
        verify(gateway, never()).addDebito(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any());
    }

    @Test
    void findAllCuotaPagosAsociaLosPagosPorCuotaYCompletaElProducto() {
        var cuota = ChequeraCuotaData.builder().chequeraCuotaId(1L).facultadId(5).tipoChequeraId(2)
                .chequeraSerieId(10L).productoId(7).alternativaId(1).cuotaId(1).build();
        var pago = ChequeraPagoData.builder().chequeraPagoId(3L).chequeraCuotaId(1L).importe(BigDecimal.TEN)
                .build();
        when(gateway.findCuotas(5, 2, 10L, 1)).thenReturn(List.of(cuota));
        when(gateway.findPagosByChequera(5, 2, 10L)).thenReturn(List.of(pago));
        when(gateway.findProductoNombre(7)).thenReturn("Arancel");

        List<ChequeraCuotaPagoData> result = service.findAllCuotaPagosByChequera(5, 2, 10L, 1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPagos()).containsExactly(pago);
        assertThat(result.get(0).getProductoNombre()).isEqualTo("Arancel");
    }

    @Test
    void constructChequeraDataEnriqueceCuotasConPagosYContexto() {
        var cuota = ChequeraCuotaData.builder().chequeraCuotaId(1L).productoId(7).build();
        var pago = ChequeraPagoData.builder().chequeraPagoId(3L).chequeraCuotaId(1L).build();
        var context = MercadoPagoContextData.builder().mercadoPagoContextId(9L).chequeraCuotaId(1L).build();
        when(gateway.findCuotasConImporte(5, 2, 10L, 1)).thenReturn(List.of(cuota));
        when(gateway.findPagosByChequera(5, 2, 10L)).thenReturn(List.of(pago));
        when(gateway.findFacultad(5)).thenReturn(FacultadData.builder().facultadId(5).nombre("Facultad").build());
        when(gateway.findTipoChequera(2)).thenReturn(TipoChequeraData.builder().nombre("Tipo").build());
        when(gateway.findPersona(new BigDecimal("47196087"), 1))
                .thenReturn(PersonaData.builder().personaId(new BigDecimal("47196087")).documentoId(1)
                        .apellido("Pérez").nombre("Ana").build());
        when(gateway.findDomicilio(new BigDecimal("47196087"), 1))
                .thenReturn(Optional.of(DomicilioData.builder().emailPersonal("a@um.edu.ar").build()));
        when(gateway.findLectivo(38)).thenReturn(LectivoData.builder().lectivoId(38).nombre("2026").build());
        when(gateway.findArancelTipo(1)).thenReturn(Optional.of(ArancelTipoData.builder().descripcion("Grado").build()));
        when(gateway.findGeografica(4)).thenReturn(Optional.of(GeograficaData.builder().nombre("Sede").build()));
        when(gateway.findActiveContext(1L)).thenReturn(Optional.of(context));
        when(gateway.findProductoNombre(7)).thenReturn("Arancel");

        ChequeraSerieDetalleData detail = service.constructChequeraData(serie());

        assertThat(detail.getFacultad().getNombre()).isEqualTo("Facultad");
        assertThat(detail.getCuotas()).hasSize(1);
        assertThat(detail.getCuotas().get(0).getProductoNombre()).isEqualTo("Arancel");
        assertThat(detail.getCuotas().get(0).getPagos()).containsExactly(pago);
        assertThat(detail.getCuotas().get(0).getMercadoPagoContext()).isSameAs(context);
    }

    private static ChequeraSerieData serie() {
        return ChequeraSerieData.builder()
                .chequeraId(100L)
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .personaId(new BigDecimal("47196087"))
                .documentoId(1)
                .lectivoId(38)
                .arancelTipoId(1)
                .geograficaId(4)
                .alternativaId(1)
                .observaciones("")
                .build();
    }

    private static ChequeraCuotaData cuota(Integer cuotaId, BigDecimal importe, OffsetDateTime vencimiento) {
        return ChequeraCuotaData.builder()
                .facultadId(5)
                .tipoChequeraId(2)
                .chequeraSerieId(10L)
                .productoId(cuotaId)
                .alternativaId(1)
                .cuotaId(cuotaId)
                .importe1(importe)
                .vencimiento1(vencimiento)
                .build();
    }

}

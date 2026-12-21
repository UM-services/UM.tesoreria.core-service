package um.tesoreria.core.hexagonal.chequera.estadoChequera.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.TesoreriaEstadoGatewayException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.HabilitacionTesoreriaSolicitud;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.ports.in.GetDebitoTipoByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.FindTesoreriaEstadoByUniqueUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.SaveTesoreriaEstadoUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EstadoChequeraGatewayAdapterTest {

    @Mock private GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    @Mock private CalculateDeudaUseCase calculateDeudaUseCase;
    @Mock private GetFacultadByIdUseCase getFacultadByIdUseCase;
    @Mock private GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    @Mock private GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    @Mock private GetLectivoByIdUseCase getLectivoByIdUseCase;
    @Mock private GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    @Mock private ChequeraFacadeUseCase chequeraFacadeUseCase;
    @Mock private GetChequeraAlternativaByUniqueUseCase getChequeraAlternativaByUniqueUseCase;
    @Mock private ChequeraDebitoUseCase chequeraDebitoUseCase;
    @Mock private GetDebitoTipoByIdUseCase getDebitoTipoByIdUseCase;
    @Mock private FindTesoreriaEstadoByUniqueUseCase findTesoreriaEstadoByUniqueUseCase;
    @Mock private SaveTesoreriaEstadoUseCase saveTesoreriaEstadoUseCase;

    private EstadoChequeraGatewayAdapter adapter() {
        return new EstadoChequeraGatewayAdapter(getChequeraSerieByUniqueUseCase, calculateDeudaUseCase,
                getFacultadByIdUseCase, getTipoChequeraByIdUseCase, getPersonaByUniqueUseCase,
                getLectivoByIdUseCase, getArancelTipoByIdUseCase, chequeraFacadeUseCase,
                getChequeraAlternativaByUniqueUseCase, chequeraDebitoUseCase, getDebitoTipoByIdUseCase,
                findTesoreriaEstadoByUniqueUseCase, saveTesoreriaEstadoUseCase);
    }

    @Test
    void mapeaCuotasConPagosYDebitos() {
        var cuota = um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaPagoData.builder()
                .productoId(2).alternativaId(1).cuotaId(1).mes(3).anho(2026)
                .importe1(new BigDecimal("100")).pagado((byte) 0).baja((byte) 0).compensada((byte) 0)
                .productoNombre("Arancel")
                .pagos(List.of(um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData.builder()
                        .orden(7).fecha(OffsetDateTime.parse("2026-03-10T00:00:00Z"))
                        .importe(new BigDecimal("100")).archivo("archivo").build()))
                .build();
        when(chequeraFacadeUseCase.findAllCuotaPagosByChequera(1, 2, 3L, 1)).thenReturn(List.of(cuota));
        var debito = new Debito();
        debito.setProductoId(2); debito.setAlternativaId(1); debito.setCuotaId(1); debito.setDebitoTipoId(4);
        debito.setCbu("cbu"); debito.setRechazado((byte) 1); debito.setMotivoRechazo("motivo");
        debito.setFechaVencimiento(OffsetDateTime.parse("2026-03-15T00:00:00Z"));
        when(chequeraDebitoUseCase.findAllByChequera(1, 2, 3L)).thenReturn(List.of(debito));

        var cuotas = adapter().findCuotaPagos(1, 2, 3L, 1);
        var debitos = adapter().findDebitos(1, 2, 3L);

        assertThat(cuotas).singleElement().satisfies(c -> {
            assertThat(c.getProductoNombre()).isEqualTo("Arancel");
            assertThat(c.getPagos()).singleElement().satisfies(p -> {
                assertThat(p.getOrden()).isEqualTo(7);
                assertThat(p.getArchivo()).isEqualTo("archivo");
            });
        });
        assertThat(debitos).singleElement().satisfies(d -> {
            assertThat(d.getCbu()).isEqualTo("cbu");
            assertThat(d.getRechazado()).isEqualTo((byte) 1);
        });
    }

    @Test
    void envuelveErroresAlGuardarLaHabilitacionYFallaSiNoExisteTipoChequera() {
        when(getTipoChequeraByIdUseCase.getTipoChequeraById(9)).thenReturn(Optional.empty());
        when(saveTesoreriaEstadoUseCase.save(1, new BigDecimal("10"), 2, new BigDecimal("50"), (byte) 1,
                "obs", OffsetDateTime.parse("2026-12-31T00:00:00Z")))
                .thenThrow(new IllegalStateException("facultad caida"));
        var solicitud = HabilitacionTesoreriaSolicitud.builder()
                .facultadId(1).personaId(new BigDecimal("10")).documentoId(2).deuda(new BigDecimal("50"))
                .manual((byte) 1).observaciones("obs")
                .fechaTope(OffsetDateTime.parse("2026-12-31T00:00:00Z")).build();

        assertThatThrownBy(() -> adapter().findTipoChequeraNombre(9))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("TipoChequera 9");
        assertThatThrownBy(() -> adapter().saveHabilitacion(solicitud))
                .isInstanceOf(TesoreriaEstadoGatewayException.class).hasMessage("facultad caida");
    }

    @Test
    void mapeaLaSerieYLaDeuda() {
        when(getChequeraSerieByUniqueUseCase.getByUnique(1, 2, 3L)).thenReturn(Optional.of(
                um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie.builder()
                        .facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                        .personaId(new BigDecimal("10")).documentoId(1).lectivoId(5).arancelTipoId(6)
                        .tipoImpresionId(7).hpum((byte) 1).becaPorcentaje(new BigDecimal("0.1")).build()));
        var deuda = new um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto();
        deuda.setDeuda(new BigDecimal("99.50"));
        when(calculateDeudaUseCase.calculateDeudaExtended(
                org.mockito.ArgumentMatchers.any(um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie.class)))
                .thenReturn(deuda);

        ChequeraSerieEstado serie = adapter().findSerie(1, 2, 3L).orElseThrow();
        assertThat(serie.getPersonaId()).isEqualByComparingTo("10");
        assertThat(serie.getHpum()).isEqualTo((byte) 1);
        assertThat(adapter().calcularDeuda(1, 2, 3L)).isEqualByComparingTo("99.50");
    }
}

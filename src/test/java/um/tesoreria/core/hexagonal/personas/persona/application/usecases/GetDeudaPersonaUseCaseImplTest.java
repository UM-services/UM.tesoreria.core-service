package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaChequera;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateDeudaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindCuotasDeudaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoCoreService;
import um.tesoreria.core.hexagonal.mercadoPagoContext.application.service.MercadoPagoProperties;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.UMPreferenceMPDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaChequeraDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaPersonaDto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class GetDeudaPersonaUseCaseImplTest {

    private static final BigDecimal PERSONA_ID = new BigDecimal("30111222");
    private static final Integer DOCUMENTO_ID = 1;
    private static final Integer FACULTAD_ID = 2;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 500L;
    private static final Integer ALTERNATIVA_ID = 1;

    private final ChequeraSerieService chequeraSerieService = mock(ChequeraSerieService.class);
    private final CalculateDeudaUseCase calculateDeudaUseCase = mock(CalculateDeudaUseCase.class);
    private final FindCuotasDeudaPersonaUseCase findCuotasDeudaPersonaUseCase =
            mock(FindCuotasDeudaPersonaUseCase.class);
    private final MercadoPagoProperties mercadoPagoProperties = new MercadoPagoProperties();
    private final MercadoPagoCoreService mercadoPagoCoreService = mock(MercadoPagoCoreService.class);

    private final GetDeudaPersonaUseCaseImpl useCase = new GetDeudaPersonaUseCaseImpl(
            chequeraSerieService, calculateDeudaUseCase, findCuotasDeudaPersonaUseCase,
            mercadoPagoProperties, mercadoPagoCoreService);

    private ChequeraSerie serie() {
        return ChequeraSerie.builder()
                .chequeraId(900L)
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .lectivoId(37)
                .alternativaId(ALTERNATIVA_ID)
                .build();
    }

    private DeudaChequera deuda() {
        return DeudaChequera.builder()
                .cuotas(1)
                .deuda(new BigDecimal("100.00"))
                .build();
    }

    private ChequeraCuotaDeudaPersona cuota(Long chequeraCuotaId, Integer alternativaId,
                                           Byte pagado, Byte baja, Byte compensada, BigDecimal importe1,
                                           Integer productoId, Integer cuotaId, String productoNombre,
                                           OffsetDateTime vencimiento1) {
        return ChequeraCuotaDeudaPersona.builder()
                .chequeraCuotaId(chequeraCuotaId)
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .productoId(productoId)
                .alternativaId(alternativaId)
                .cuotaId(cuotaId)
                .mes(3)
                .anho(2026)
                .vencimiento1(vencimiento1)
                .importe1(importe1)
                .pagado(pagado)
                .baja(baja)
                .compensada(compensada)
                .productoNombre(productoNombre)
                .build();
    }

    @Test
    void deudaExtendedUsaProyeccionLigeraYArmaVencimientos() {
        mercadoPagoProperties.setPreferenceOnDeuda(false);
        ChequeraSerie serie = serie();
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoId(PERSONA_ID, DOCUMENTO_ID, null))
                .thenReturn(List.of(serie));
        when(calculateDeudaUseCase.calculateDeudaExtended(
                org.mockito.ArgumentMatchers.any(CalculateDeudaUseCase.SerieDeuda.class))).thenReturn(deuda());

        OffsetDateTime vencimiento = OffsetDateTime.parse("2026-03-15T03:00:00Z");
        when(findCuotasDeudaPersonaUseCase.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                FACULTAD_ID, TIPO_CHEQUERA_ID, List.of(CHEQUERA_SERIE_ID)))
                .thenReturn(List.of(
                        cuota(11L, ALTERNATIVA_ID, (byte) 0, (byte) 0, (byte) 0,
                                new BigDecimal("100.00"), 3, 1, "Arancel", vencimiento),
                        // Otra alternativa: se filtra por la alternativa de la serie.
                        cuota(12L, 2, (byte) 0, (byte) 0, (byte) 0,
                                new BigDecimal("100.00"), 3, 2, "Arancel", vencimiento),
                        // Cuota pagada: no debe generar vencimiento ni consultar Mercado Pago.
                        cuota(13L, ALTERNATIVA_ID, (byte) 1, (byte) 0, (byte) 0,
                                new BigDecimal("100.00"), 3, 3, "Arancel", vencimiento)));
        when(mercadoPagoCoreService.makeContextCuota(11L))
                .thenReturn(UMPreferenceMPDto.builder()
                        .mercadoPagoContext(MercadoPagoContext.builder()
                                .mercadoPagoContextId(7L)
                                .fechaVencimiento(OffsetDateTime.parse("2026-03-15T03:00:00Z"))
                                .importe(new BigDecimal("100.00"))
                                .initPoint("https://mercadopago/checkout")
                                .build())
                        .build());

        DeudaPersonaDto result = useCase.deudaByPersonaExtended(PERSONA_ID, DOCUMENTO_ID);

        assertThat(result.getCuotas()).isEqualTo(1);
        assertThat(result.getDeuda()).isEqualByComparingTo("100.00");
        assertThat(result.getDeudas()).hasSize(1);
        assertThat(result.getVencimientos()).singleElement().satisfies(v -> {
            assertThat(v.getChequeraCuotaId()).isEqualTo(11L);
            assertThat(v.getMercadoPagoContextId()).isEqualTo(7L);
            assertThat(v.getProducto()).isEqualTo("Arancel");
            assertThat(v.getPeriodo()).isEqualTo("3/2026");
            assertThat(v.getVencimiento()).isEqualTo("15/03/2026");
            assertThat(v.getImporte()).isEqualByComparingTo("100.00");
            assertThat(v.getInitPoint()).isEqualTo("https://mercadopago/checkout");
        });
        verify(findCuotasDeudaPersonaUseCase)
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                        FACULTAD_ID, TIPO_CHEQUERA_ID, List.of(CHEQUERA_SERIE_ID));
        verify(mercadoPagoCoreService).makeContextCuota(11L);
        verifyNoMoreInteractions(mercadoPagoCoreService);
    }

    @Test
    void deudaExtendedAgrupaSeriesPorFacultadYTipo() {
        ChequeraSerie serie1 = serie();
        ChequeraSerie serie2 = ChequeraSerie.builder()
                .chequeraId(901L)
                .facultadId(3)
                .tipoChequeraId(2)
                .chequeraSerieId(501L)
                .personaId(PERSONA_ID)
                .documentoId(DOCUMENTO_ID)
                .lectivoId(37)
                .alternativaId(1)
                .build();
        DeudaChequera sinDeuda = DeudaChequera.builder()
                .cuotas(0)
                .deuda(BigDecimal.ZERO)
                .build();
        when(chequeraSerieService.findAllByPersonaIdAndDocumentoId(PERSONA_ID, DOCUMENTO_ID, null))
                .thenReturn(List.of(serie1, serie2));
        when(calculateDeudaUseCase.calculateDeudaExtended(
                org.mockito.ArgumentMatchers.any(CalculateDeudaUseCase.SerieDeuda.class))).thenReturn(sinDeuda);
        when(findCuotasDeudaPersonaUseCase.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                2, 2, List.of(500L))).thenReturn(List.of());
        when(findCuotasDeudaPersonaUseCase.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                3, 2, List.of(501L))).thenReturn(List.of());

        useCase.deudaByPersonaExtended(PERSONA_ID, DOCUMENTO_ID);

        verify(findCuotasDeudaPersonaUseCase)
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(2, 2, List.of(500L));
        verify(findCuotasDeudaPersonaUseCase)
                .findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(3, 2, List.of(501L));
    }
}

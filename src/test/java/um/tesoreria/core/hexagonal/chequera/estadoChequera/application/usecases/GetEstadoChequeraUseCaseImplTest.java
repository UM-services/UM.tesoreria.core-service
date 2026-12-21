package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.application.exception.ChequeraSerieEstadoException;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.AlternativaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ChequeraSerieEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.CuotaPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoChequeraEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.DebitoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoChequera;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.EstadoCuota;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.PersonaEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.ProductoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.EstadoChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.TipoImpresionNombrePort;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetEstadoChequeraUseCaseImplTest {

    private static final Integer FACULTAD_ID = 1;
    private static final Integer TIPO_CHEQUERA_ID = 2;
    private static final Long CHEQUERA_SERIE_ID = 12345L;
    private static final Integer ALTERNATIVA_ID = 1;
    private static final Integer DEBITO_TIPO_ID = 2;
    private static final Integer MATRICULA_ID = 1;
    private static final Integer ARANCEL_ID = 2;
    private static final ZoneOffset MENDOZA = ZoneOffset.ofHours(-3);

    private final EstadoChequeraGateway gateway = mock(EstadoChequeraGateway.class);
    private final TipoImpresionNombrePort tipoImpresionService = mock(TipoImpresionNombrePort.class);

    private final GetEstadoChequeraUseCaseImpl useCase = useCaseAt(Instant.now());

    private GetEstadoChequeraUseCaseImpl useCaseAt(Instant ahora) {
        return new GetEstadoChequeraUseCaseImpl(gateway, tipoImpresionService,
                Clock.fixed(ahora, ZoneId.of("America/Argentina/Buenos_Aires")));
    }

    private ChequeraSerieEstado.ChequeraSerieEstadoBuilder serieBuilder() {
        return ChequeraSerieEstado.builder()
                .facultadId(FACULTAD_ID)
                .tipoChequeraId(TIPO_CHEQUERA_ID)
                .chequeraSerieId(CHEQUERA_SERIE_ID)
                .personaId(BigDecimal.valueOf(12345678))
                .documentoId(1)
                .lectivoId(37)
                .arancelTipoId(5)
                .tipoImpresionId(1)
                .becaPorcentaje(new BigDecimal("0.15"));
    }

    @BeforeEach
    void datosDeLaChequera() {
        ChequeraSerieEstado serie = serieBuilder().hpum((byte) 1).build();
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID)).thenReturn(Optional.of(serie));
        when(gateway.findFacultadNombre(FACULTAD_ID)).thenReturn(Optional.of("Facultad de Ingeniería"));
        when(gateway.findTipoChequeraNombre(TIPO_CHEQUERA_ID)).thenReturn("Matrícula y Arancel");
        when(gateway.findPersona(BigDecimal.valueOf(12345678), 1))
                .thenReturn(Optional.of(PersonaEstado.builder().apellido("MUÑOZ").nombre("Ana Ejemplo").build()));
        when(gateway.findLectivoNombre(37)).thenReturn(Optional.of("Lectivo 2026 - 2027"));
        when(gateway.findArancelTipoDescripcion(5)).thenReturn(Optional.of("Ciclo Completo"));
        when(tipoImpresionService.findNombreByTipoImpresionId(1)).thenReturn(Optional.of("Rapipago"));
    }

    @Test
    void mapsTheHeaderFromTheChequeraSerieAndItsLookups() {
        EstadoChequera estado = estado();

        assertThat(estado.hpum()).isTrue();

        assertThat(estado.facultadId()).isEqualTo(FACULTAD_ID);
        assertThat(estado.facultadNombre()).isEqualTo("Facultad de Ingeniería");
        assertThat(estado.tipoChequeraId()).isEqualTo(TIPO_CHEQUERA_ID);
        assertThat(estado.tipoChequeraNombre()).isEqualTo("Matrícula y Arancel");
        assertThat(estado.chequeraSerieId()).isEqualTo(CHEQUERA_SERIE_ID);
        assertThat(estado.personaId()).isEqualByComparingTo("12345678");
        assertThat(estado.personaApellido()).isEqualTo("MUÑOZ");
        assertThat(estado.personaNombre()).isEqualTo("Ana Ejemplo");
        assertThat(estado.arancelTipoDescripcion()).isEqualTo("Ciclo Completo");
        assertThat(estado.lectivoNombre()).isEqualTo("Lectivo 2026 - 2027");
        assertThat(estado.becaPorcentaje()).isEqualByComparingTo("0.15");
        assertThat(estado.tipoImpresionNombre()).isEqualTo("Rapipago");
        assertThat(estado.alternativaId()).isEqualTo(ALTERNATIVA_ID);
    }

    @Test
    void ordersTheProductsByProductoIdEvenWhenTheyArriveInReverse() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(
                        cuota(ARANCEL_ID, 1, "331000", null),
                        cuota(MATRICULA_ID, 1, "182000", null),
                        cuota(ARANCEL_ID, 2, "331000", null)));

        EstadoChequera estado = estado();

        assertThat(estado.productos()).extracting(ProductoEstado::productoId).containsExactly(MATRICULA_ID, ARANCEL_ID);
        assertThat(estado.productos().get(1).cuotas()).extracting(CuotaEstado::cuotaId).containsExactly(1, 2);
    }

    @Test
    void takesTheTitleInstallmentCountAndTotalsFromTheSelectedAlternative() {
        PagoEstado pago = pago(0, OffsetDateTime.of(2026, 6, 19, 10, 0, 0, 0, ZoneOffset.UTC),
                "331000", "MercadoPago");
        CuotaPagoEstado cuota = cuota(ARANCEL_ID, 1, "331000", pago);
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota));
        when(gateway.findAlternativa(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ARANCEL_ID, ALTERNATIVA_ID))
                .thenReturn(Optional.of(alternativa("Arancel Mensual", 12)));

        ProductoEstado arancel = estado().productos().get(0);

        assertThat(arancel.nombre()).isEqualTo("Arancel");
        assertThat(arancel.tituloCuota()).isEqualTo("Arancel Mensual");
        assertThat(arancel.totalCuotas()).isEqualTo(12);
        // El total y lo pagado se calculan con las cuotas de la alternativa pedida, no con
        // chequera_total (que es global y mezclaba la alternativa en $0 con la de $150.000).
        assertThat(arancel.total()).isEqualByComparingTo("331000");
        assertThat(arancel.pagado()).isEqualByComparingTo("331000");
        assertThat(arancel.deuda()).isEqualByComparingTo("0");
    }

    @Test
    void fallsBackToTheProductNameAndTheReceivedCuotasWhenThereIsNoAlternativa() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota(ARANCEL_ID, 1, "331000", null), cuota(ARANCEL_ID, 2, "331000", null)));
        when(gateway.findAlternativa(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ARANCEL_ID, ALTERNATIVA_ID))
                .thenThrow(new IllegalStateException("sin alternativa"));

        ProductoEstado arancel = estado().productos().get(0);

        assertThat(arancel.tituloCuota()).isEqualTo("Arancel");
        assertThat(arancel.totalCuotas()).isEqualTo(2);
        assertThat(arancel.total()).isEqualByComparingTo("662000");
        assertThat(arancel.pagado()).isEqualByComparingTo("0");
    }

    @Test
    void takesTheFirstPaymentOfEachCuotaAndLeavesUnpaidCuotasWithoutPaymentData() {
        PagoEstado primero = pago(0, OffsetDateTime.of(2026, 6, 19, 10, 0, 0, 0, ZoneOffset.UTC), "182000", "D2026062301_30000000000");
        PagoEstado segundo = pago(1, OffsetDateTime.of(2026, 7, 1, 10, 0, 0, 0, ZoneOffset.UTC), "5", "otro");
        CuotaPagoEstado paga = cuota(MATRICULA_ID, 1, "182000", primero);
        paga.setPagos(List.of(primero, segundo));
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(paga, cuota(MATRICULA_ID, 2, "193000", null)));

        List<CuotaEstado> cuotas = estado().productos().get(0).cuotas();

        assertThat(cuotas.get(0).ordenPago()).isZero();
        assertThat(cuotas.get(0).fechaPago()).isEqualTo(LocalDate.of(2026, 6, 19));
        assertThat(cuotas.get(0).importePagado()).isEqualByComparingTo("182000");
        assertThat(cuotas.get(0).referenciaPago()).isEqualTo("D2026062301_30000000000");
        assertThat(cuotas.get(1).ordenPago()).isNull();
        assertThat(cuotas.get(1).fechaPago()).isNull();
        assertThat(cuotas.get(1).importePagado()).isNull();
        assertThat(cuotas.get(1).referenciaPago()).isNull();
    }

    @Test
    void keepsTheCalendarDayOfThePrimerVencimientoAndConvertsPaymentDatesToUtc() {
        // 23:00 en Mendoza ya es el día siguiente en UTC: el vencimiento conserva su día, el pago no.
        CuotaPagoEstado cuota = cuota(MATRICULA_ID, 1, "182000",
                pago(0, OffsetDateTime.of(2026, 6, 19, 22, 0, 0, 0, MENDOZA), "182000", "MercadoPago"));
        cuota.setVencimiento1(OffsetDateTime.of(2026, 6, 10, 23, 0, 0, 0, MENDOZA));
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota));

        CuotaEstado mapeada = estado().productos().get(0).cuotas().get(0);

        assertThat(mapeada.primerVencimiento()).isEqualTo(LocalDate.of(2026, 6, 10));
        assertThat(mapeada.fechaPago()).isEqualTo(LocalDate.of(2026, 6, 20));
    }

    @Test
    void resolvesEachEstadoCuota() {
        CuotaPagoEstado baja = cuota(ARANCEL_ID, 1, "100", null);
        baja.setBaja((byte) 1);
        CuotaPagoEstado compensada = cuota(ARANCEL_ID, 2, "100", null);
        compensada.setCompensada((byte) 1);
        CuotaPagoEstado pagada = cuota(ARANCEL_ID, 3, "100", null);
        pagada.setPagado((byte) 1);
        CuotaPagoEstado aDefinirNulo = cuota(ARANCEL_ID, 4, "100", null);
        aDefinirNulo.setImporte1(null);
        CuotaPagoEstado aDefinirCero = cuota(ARANCEL_ID, 5, "0", null);
        CuotaPagoEstado vencida = cuota(ARANCEL_ID, 6, "100", null);
        vencida.setVencimiento1(OffsetDateTime.of(2000, 1, 10, 0, 0, 0, 0, MENDOZA));
        CuotaPagoEstado pendiente = cuota(ARANCEL_ID, 7, "100", null);
        pendiente.setVencimiento1(OffsetDateTime.of(2999, 1, 10, 0, 0, 0, 0, MENDOZA));
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(baja, compensada, pagada, aDefinirNulo, aDefinirCero, vencida, pendiente));

        List<CuotaEstado> cuotas = estado().productos().get(0).cuotas();

        assertThat(cuotas).extracting(CuotaEstado::estado).containsExactly(EstadoCuota.BAJA, EstadoCuota.COMPENSADA,
                EstadoCuota.PAGADA, EstadoCuota.A_DEFINIR, EstadoCuota.A_DEFINIR, EstadoCuota.VENCIDA,
                EstadoCuota.PENDIENTE);
    }

    @Test
    void estadoCuotaFollowsThePriorityOrder() {
        CuotaPagoEstado bajaYPagada = cuota(ARANCEL_ID, 1, "100", null);
        bajaYPagada.setBaja((byte) 1);
        bajaYPagada.setPagado((byte) 1);
        CuotaPagoEstado compensadaYPagada = cuota(ARANCEL_ID, 2, "100", null);
        compensadaYPagada.setCompensada((byte) 1);
        compensadaYPagada.setPagado((byte) 1);
        CuotaPagoEstado pagadaSinImporte = cuota(ARANCEL_ID, 3, "0", null);
        pagadaSinImporte.setPagado((byte) 1);
        CuotaPagoEstado sinImporteYVencida = cuota(ARANCEL_ID, 4, "0", null);
        sinImporteYVencida.setVencimiento1(OffsetDateTime.of(2000, 1, 10, 0, 0, 0, 0, MENDOZA));
        CuotaPagoEstado flagsEnCero = cuota(ARANCEL_ID, 5, "100", null);
        flagsEnCero.setBaja((byte) 0);
        flagsEnCero.setCompensada((byte) 0);
        flagsEnCero.setPagado((byte) 0);
        flagsEnCero.setVencimiento1(OffsetDateTime.of(2999, 1, 10, 0, 0, 0, 0, MENDOZA));
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(bajaYPagada, compensadaYPagada, pagadaSinImporte, sinImporteYVencida, flagsEnCero));

        List<CuotaEstado> cuotas = estado().productos().get(0).cuotas();

        assertThat(cuotas).extracting(CuotaEstado::estado).containsExactly(EstadoCuota.BAJA, EstadoCuota.COMPENSADA,
                EstadoCuota.PAGADA, EstadoCuota.A_DEFINIR, EstadoCuota.PENDIENTE);
    }

    @Test
    void hoyIsTheArgentinianCalendarDayEvenWhenUtcIsAlreadyTomorrow() {
        // 2026-06-10 22:00 en Buenos Aires = 2026-06-11 01:00 UTC: en Argentina todavía es el 10.
        Instant ahora = OffsetDateTime.of(2026, 6, 10, 22, 0, 0, 0, MENDOZA).toInstant();
        CuotaPagoEstado venceHoy = cuota(ARANCEL_ID, 1, "100", null);
        venceHoy.setVencimiento1(OffsetDateTime.of(2026, 6, 10, 0, 0, 0, 0, MENDOZA));
        CuotaPagoEstado venceAyer = cuota(ARANCEL_ID, 2, "100", null);
        venceAyer.setVencimiento1(OffsetDateTime.of(2026, 6, 9, 0, 0, 0, 0, MENDOZA));
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(venceHoy, venceAyer));

        List<CuotaEstado> cuotas = useCaseAt(ahora)
                .getEstadoChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID)
                .productos().get(0).cuotas();

        // Con "hoy" en UTC (día 11) la cuota que vence el 10 figuraría VENCIDA unas horas antes de tiempo.
        assertThat(cuotas).extracting(CuotaEstado::estado).containsExactly(EstadoCuota.PENDIENTE, EstadoCuota.VENCIDA);
    }

    @Test
    void unaAlternativaEnCeroNoHeredaElTotalDeLaOtraAlternativa() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota(ARANCEL_ID, 1, "0", null)));

        ProductoEstado arancel = estado().productos().get(0);

        // Antes, chequera_total (global, $150.000) hacía que la alternativa 1 en $0 mostrara
        // total y pagado de la alternativa 2.
        assertThat(arancel.total()).isEqualByComparingTo("0");
        assertThat(arancel.pagado()).isEqualByComparingTo("0");
        assertThat(arancel.deuda()).isEqualByComparingTo("0");
    }

    @Test
    void deudaIsTotalMinusPagadoForTheSelectedAlternative() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota(MATRICULA_ID, 1, "182000", null), cuota(ARANCEL_ID, 1, "331000", null)));

        List<ProductoEstado> productos = estado().productos();

        assertThat(productos.get(0).total()).isEqualByComparingTo("182000");
        assertThat(productos.get(0).pagado()).isEqualByComparingTo("0");
        assertThat(productos.get(0).deuda()).isEqualByComparingTo("182000");
        assertThat(productos.get(1).total()).isEqualByComparingTo("331000");
        assertThat(productos.get(1).deuda()).isEqualByComparingTo("331000");
    }

    @Test
    void leavesTheOptionalHeaderDataNullWhenTheLookupsFail() {
        when(gateway.findFacultadNombre(FACULTAD_ID)).thenThrow(new IllegalStateException("facultad"));
        when(gateway.findPersona(BigDecimal.valueOf(12345678), 1)).thenThrow(new IllegalStateException("persona"));
        when(gateway.findLectivoNombre(37)).thenThrow(new IllegalStateException("lectivo"));
        when(gateway.findArancelTipoDescripcion(5)).thenThrow(new IllegalStateException("arancel"));
        when(tipoImpresionService.findNombreByTipoImpresionId(1)).thenReturn(Optional.empty());

        EstadoChequera estado = estado();

        assertThat(estado.facultadNombre()).isNull();
        assertThat(estado.personaApellido()).isNull();
        assertThat(estado.personaNombre()).isNull();
        assertThat(estado.lectivoNombre()).isNull();
        assertThat(estado.arancelTipoDescripcion()).isNull();
        assertThat(estado.tipoImpresionNombre()).isNull();
        // Lo que sí es obligatorio se mantiene.
        assertThat(estado.tipoChequeraNombre()).isEqualTo("Matrícula y Arancel");
        assertThat(estado.chequeraSerieId()).isEqualTo(CHEQUERA_SERIE_ID);
    }

    @Test
    void takesTheDebitAmountFromTheMatchingCuotaAndConvertsItsDatesToUtc() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of(cuota(MATRICULA_ID, 1, "182000", null), cuota(ARANCEL_ID, 1, "331000", null)));
        DebitoChequeraEstado debito = DebitoChequeraEstado.builder()
                .productoId(ARANCEL_ID)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(1)
                .debitoTipoId(DEBITO_TIPO_ID)
                .cbu("1234567890123456789012")
                .fechaVencimiento(OffsetDateTime.of(2026, 7, 22, 21, 0, 0, 0, MENDOZA))
                .fechaEnvio(OffsetDateTime.of(2026, 7, 3, 10, 30, 0, 0, MENDOZA))
                .rechazado((byte) 1)
                .motivoRechazo("0011000100")
                .build();
        DebitoChequeraEstado sinCuota = DebitoChequeraEstado.builder()
                .productoId(ARANCEL_ID)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(99)
                .debitoTipoId(DEBITO_TIPO_ID)
                .build();
        // findAllByChequera de 3 args: trae TODOS los tipos de débito juntos, no uno solo.
        when(gateway.findDebitos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(List.of(debito, sinCuota));
        when(gateway.findDebitoTipoNombre(DEBITO_TIPO_ID)).thenReturn(Optional.of("Débito Directo"));

        List<DebitoEstado> debitos = estado().debitos();

        assertThat(debitos).hasSize(2);
        assertThat(debitos.get(0).importe()).isEqualByComparingTo("331000");
        assertThat(debitos.get(0).cbu()).isEqualTo("1234567890123456789012");
        assertThat(debitos.get(0).tipoDebito()).isEqualTo("Débito Directo");
        assertThat(debitos.get(0).fechaVencimiento()).isEqualTo(LocalDate.of(2026, 7, 23));
        assertThat(debitos.get(0).fechaEnvio()).isEqualTo(LocalDateTime.of(2026, 7, 3, 13, 30));
        assertThat(debitos.get(0).rechazado()).isTrue();
        assertThat(debitos.get(0).motivoRechazo()).isEqualTo("0011000100");
        // Sin cuota que coincida, el importe queda en cero y el débito no figura rechazado.
        assertThat(debitos.get(1).importe()).isEqualByComparingTo("0");
        assertThat(debitos.get(1).rechazado()).isFalse();
        assertThat(debitos.get(1).fechaEnvio()).isNull();
    }

    @Test
    void tipoDebitoIsNullWhenTheDebitoTipoIsNotFound() {
        when(gateway.findCuotaPagos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID))
                .thenReturn(List.of());
        DebitoChequeraEstado debito = DebitoChequeraEstado.builder()
                .productoId(ARANCEL_ID)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(1)
                .debitoTipoId(99)
                .build();
        when(gateway.findDebitos(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(List.of(debito));
        when(gateway.findDebitoTipoNombre(99)).thenThrow(new IllegalStateException("sin tipo de débito"));

        assertThat(estado().debitos().get(0).tipoDebito()).isNull();
    }

    @Test
    void failsWhenTheChequeraDoesNotExist() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(this::estado)
                .isInstanceOf(ChequeraSerieEstadoException.class)
                .hasMessage("Cannot find ChequeraSerie 1/2/12345");
    }

    @Test
    void hpumIsFalseWhenTheChequeraSerieHasNoHpumFlag() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(serieBuilder().hpum(null).build()));

        assertThat(estado().hpum()).isFalse();
    }

    @Test
    void hpumIsFalseWhenTheChequeraSerieHasHpumZero() {
        when(gateway.findSerie(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID))
                .thenReturn(Optional.of(serieBuilder().hpum((byte) 0).build()));

        assertThat(estado().hpum()).isFalse();
    }

    private EstadoChequera estado() {
        return useCase.getEstadoChequera(FACULTAD_ID, TIPO_CHEQUERA_ID, CHEQUERA_SERIE_ID, ALTERNATIVA_ID);
    }

    private static CuotaPagoEstado cuota(Integer productoId, Integer cuotaId, String importe, PagoEstado pago) {
        return CuotaPagoEstado.builder()
                .productoId(productoId)
                .alternativaId(ALTERNATIVA_ID)
                .cuotaId(cuotaId)
                .mes(cuotaId + 2)
                .anho(2026)
                .importe1(new BigDecimal(importe))
                .vencimiento1(OffsetDateTime.of(2026, cuotaId + 2, 10, 0, 0, 0, 0, MENDOZA))
                .productoNombre(productoId.equals(MATRICULA_ID) ? "Matrícula" : "Arancel")
                .pagos(pago == null ? List.of() : List.of(pago))
                .build();
    }

    private static PagoEstado pago(int orden, OffsetDateTime fecha, String importe, String archivo) {
        return PagoEstado.builder()
                .orden(orden)
                .fecha(fecha)
                .importe(new BigDecimal(importe))
                .archivo(archivo)
                .build();
    }

    private static AlternativaEstado alternativa(String titulo, int cuotas) {
        return AlternativaEstado.builder().titulo(titulo).cuotas(cuotas).build();
    }
}

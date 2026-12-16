package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.exception.FacturacionElectronicaAutomaticaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.ComprobanteFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.DatosFiscalesFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PagoFacturable;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.PreparacionFacturacion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreparadorFacturacionTest {

    private final PreparadorFacturacion preparador = new PreparadorFacturacion();

    @Test
    void conDelegacionUsaCuitRazonSocialYCondicionIva() {
        PagoFacturable pago = pago();
        DatosFiscalesFacturacion fiscal = DatosFiscalesFacturacion.builder()
                .cuit("20-12345678-9").razonSocial("  Empresa SA  ").condicionIva("Responsable Inscripto").build();

        PreparacionFacturacion prep = preparador.preparar(pago, fiscal, comprobante(), LocalDate.of(2026, 12, 15));

        assertThat(prep.getSolicitud().getTipoDocumento()).isEqualTo(80);
        assertThat(prep.getSolicitud().getDocumento()).isEqualTo("20123456789");
        assertThat(prep.getSolicitud().getTipoAfip()).isEqualTo(15);
        assertThat(prep.getSolicitud().getPuntoVenta()).isEqualTo(5);
        assertThat(prep.getSolicitud().getTotal()).isEqualByComparingTo("216770.00");
        assertThat(prep.getSolicitud().getIdCondicionIva()).isEqualTo(5);
        assertThat(prep.getTipoDocumento()).isEqualTo("CUIT");
        assertThat(prep.getApellido()).isEqualTo("Empresa SA");
        assertThat(prep.getNombre()).isEmpty();
        assertThat(prep.getCuit()).isEqualTo("20123456789");
        assertThat(prep.getCondicionIva()).isEqualTo("Responsable Inscripto");
        assertThat(prep.getFechaRecibo()).isEqualTo(OffsetDateTime.parse("2026-12-15T00:00:00Z"));
    }

    @Test
    void sinDelegacionCaeADuNombreYConsumidorFinal() {
        PagoFacturable pago = pago();
        PreparacionFacturacion prep = preparador.preparar(pago, null, comprobante(), LocalDate.of(2026, 12, 15));

        assertThat(prep.getSolicitud().getTipoDocumento()).isEqualTo(96);
        assertThat(prep.getSolicitud().getDocumento()).isEqualTo("49787865");
        assertThat(prep.getTipoDocumento()).isEqualTo("DU");
        assertThat(prep.getApellido()).isEqualTo("CIVELLI CAMARGO");
        assertThat(prep.getNombre()).isEqualTo("Lorenzo Dante");
        assertThat(prep.getCondicionIva()).isEqualTo("Consumidor Final");
        assertThat(prep.getFechaRecibo()).isEqualTo(OffsetDateTime.parse("2026-12-15T00:00:00Z"));
    }

    @Test
    void rechazaComprobanteNoElectronico() {
        ComprobanteFacturacion comprobante = comprobante();
        comprobante.setFacturacionElectronica((byte) 0);
        assertThatThrownBy(() -> preparador.preparar(pago(), null, comprobante, LocalDate.of(2026, 12, 15)))
                .isInstanceOf(FacturacionElectronicaAutomaticaException.class);
    }

    private PagoFacturable pago() {
        return PagoFacturable.builder()
                .chequeraPagoId(10L).chequeraId(331566L)
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(10)
                .personaId(new BigDecimal("49787865"))
                .personaApellido("CIVELLI CAMARGO").personaNombre("Lorenzo Dante")
                .importe(new BigDecimal("216770"))
                .build();
    }

    private ComprobanteFacturacion comprobante() {
        return ComprobanteFacturacion.builder()
                .comprobanteId(14).descripcion("Recibos C").facturacionElectronica((byte) 1)
                .comprobanteAfipId(15).puntoVenta(5).build();
    }
}

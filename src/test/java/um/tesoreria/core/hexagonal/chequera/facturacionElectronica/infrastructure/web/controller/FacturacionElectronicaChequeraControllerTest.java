package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturadorReciboException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.FacturacionElectronicaChequeraService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.mapper.FacturacionElectronicaChequeraDtoMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebMvcTest(FacturacionElectronicaChequeraController.class)
@Import(FacturacionElectronicaChequeraDtoMapper.class)
class FacturacionElectronicaChequeraControllerTest {

    private static final String BASE = "/api/tesoreria/core/chequera/facturacionElectronica";
    private static final String SERIE = BASE + "/1/2/100";

    @Autowired
    private MockMvcTester mockMvc;
    @MockitoBean
    private FacturacionElectronicaChequeraService service;

    @Test
    void devuelveDetalleConDelegacionRecibosYPagos() {
        when(service.getDetalle(5L, 1, 2, 100L)).thenReturn(new DetalleFacturacionElectronica(
                DelegacionFacturacionElectronica.builder()
                        .chequeraFacturacionElectronicaId(9L)
                        .chequeraId(55L)
                        .cuit("20123456789")
                        .razonSocial("Razón")
                        .domicilio("Domicilio")
                        .email("ana@example.com")
                        .condicionIva("Consumidor Final")
                        .build(),
                List.of(ReciboFacturacionElectronica.builder()
                        .facturacionElectronicaId(12L)
                        .chequeraPagoId(7L)
                        .comprobanteId(3)
                        .numeroComprobante(1000L)
                        .comprobanteDescripcion("Factura C")
                        .apellido("Pérez")
                        .nombre("Ana")
                        .cuit("20123456789")
                        .condicionIva("Consumidor Final")
                        .importe(new BigDecimal("1500.50"))
                        .cae("12345678901234")
                        .fechaRecibo(OffsetDateTime.parse("2026-12-15T00:00:00Z"))
                        .enviada((byte) 1)
                        .retries(0)
                        .build()),
                List.of(PagoFacturacionElectronica.builder()
                        .chequeraPagoId(7L)
                        .alternativaId(1)
                        .fecha(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                        .importe(new BigDecimal("1500.50"))
                        .idMercadoPago("MP-1")
                        .productoNombre("Arancel")
                        .tipoPagoNombre("MercadoPago")
                        .cuotaMes(3)
                        .cuotaAnho(2026)
                        .cuotaVencimiento1(OffsetDateTime.parse("2026-12-15T00:00:00Z"))
                        .cuotaImporte1(new BigDecimal("1500.50"))
                        .build())));

        var response = mockMvc.get().uri(SERIE)
                .header("X-User-Id", "5")
                .accept(MediaType.APPLICATION_JSON)
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.delegacion.chequeraFacturacionElectronicaId").isEqualTo(9);
        response.bodyJson().extractingPath("$.delegacion.cuit").isEqualTo("20123456789");
        response.bodyJson().extractingPath("$.recibos[0].comprobante.descripcion").isEqualTo("Factura C");
        response.bodyJson().extractingPath("$.recibos[0].enviada").isEqualTo(1);
        response.bodyJson().extractingPath("$.pagos[0].producto.nombre").isEqualTo("Arancel");
        response.bodyJson().extractingPath("$.pagos[0].tipoPago.nombre").isEqualTo("MercadoPago");
        response.bodyJson().extractingPath("$.pagos[0].chequeraCuota.mes").isEqualTo(3);
        response.bodyJson().extractingPath("$.pagos[0].idMercadoPago").isEqualTo("MP-1");
    }

    @Test
    void mapeaNotFoundYValidacionEnDetalle() {
        when(service.getDetalle(5L, 1, 2, 100L))
                .thenThrow(new FacturacionElectronicaChequeraNotFoundException("No existe"));
        mockMvc.get().uri(SERIE).header("X-User-Id", "5").assertThat().hasStatus(404);

        org.mockito.Mockito.doThrow(new FacturacionElectronicaChequeraException("bad"))
                .when(service).getDetalle(5L, 1, 2, 100L);
        mockMvc.get().uri(SERIE).header("X-User-Id", "5").assertThat().hasStatus(400);
    }

    @Test
    void guardaDelegacion() {
        when(service.saveDelegacion(eq(5L), eq(1), eq(2), eq(100L), any())).thenReturn(
                DelegacionFacturacionElectronica.builder()
                        .chequeraFacturacionElectronicaId(9L)
                        .chequeraId(55L)
                        .cuit("20123456789")
                        .razonSocial("Razón")
                        .domicilio("Domicilio")
                        .email("ana@example.com")
                        .condicionIva("Exento")
                        .build());

        var response = mockMvc.put().uri(SERIE + "/delegacion")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "cuit": "20-12345678-9",
                          "razonSocial": "Razón",
                          "domicilio": "Domicilio",
                          "email": "ana@example.com",
                          "condicionIva": "Exento"
                        }
                        """)
                .assertThat()
                .hasStatusOk();

        response.bodyJson().extractingPath("$.chequeraFacturacionElectronicaId").isEqualTo(9);
        response.bodyJson().extractingPath("$.cuit").isEqualTo("20123456789");
    }

    @Test
    void eliminaDelegacionYRespondeNoContent() {
        mockMvc.delete().uri(SERIE + "/delegacion")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatus(204);

        org.mockito.Mockito.doThrow(new FacturacionElectronicaChequeraNotFoundException("SIN Datos"))
                .when(service).deleteDelegacion(5L, 1, 2, 100L);
        mockMvc.delete().uri(SERIE + "/delegacion")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatus(404);
    }

    @Test
    void enviaReciboYPropagaErrores() {
        when(service.enviarRecibo(5L, 12L)).thenReturn("Proceso de envío iniciado");
        var response = mockMvc.post().uri(BASE + "/recibo/12/enviar")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatusOk();
        response.bodyJson().extractingPath("$.mensaje").isEqualTo("Proceso de envío iniciado");

        when(service.enviarRecibo(5L, 99L))
                .thenThrow(new FacturacionElectronicaChequeraNotFoundException("No existe"));
        mockMvc.post().uri(BASE + "/recibo/99/enviar")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatus(404);

        when(service.enviarRecibo(5L, 98L)).thenThrow(new FacturadorReciboException("caído"));
        mockMvc.post().uri(BASE + "/recibo/98/enviar")
                .header("X-User-Id", "5")
                .assertThat()
                .hasStatus(502);
    }

    @Test
    void generaRecibosEmitidosComoXlsx() {
        byte[] bytes = new byte[]{1, 2, 3};
        when(service.generarRecibosEmitidos(5L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15)))
                .thenReturn(bytes);

        var response = mockMvc.post().uri(BASE + "/recibos-emitidos")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fechaDesde\":\"2026-12-01\",\"fechaHasta\":\"2026-12-15\"}")
                .exchange();

        assertThat(response).hasStatusOk();
        assertThat(response.getResponse().getHeader("Content-Disposition"))
                .contains("recibos-emitidos.xlsx");
        assertThat(response.getResponse().getContentType()).contains("spreadsheetml");
        assertThat(response.getResponse().getContentAsByteArray()).isEqualTo(bytes);
    }

    @Test
    void rechazaRangoNuloEnRecibosEmitidos() {
        when(service.generarRecibosEmitidos(5L, null, null))
                .thenThrow(new FacturacionElectronicaChequeraException("Debe indicar fechaDesde y fechaHasta"));

        mockMvc.post().uri(BASE + "/recibos-emitidos")
                .header("X-User-Id", "5")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}")
                .assertThat()
                .hasStatus(400);
    }

    @Test
    void declaraLosPermisosPorEndpoint() {
        Map<String, String> permisos = Arrays.stream(FacturacionElectronicaChequeraController.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(RequierePermiso.class))
                .collect(Collectors.toMap(method -> method.getName(),
                        method -> method.getAnnotation(RequierePermiso.class).value()));

        assertThat(permisos).containsEntry("getDetalle", "chequeras.facturacionElectronica.consultar");
        assertThat(permisos).containsEntry("saveDelegacion", "chequeras.facturacionElectronica.delegar");
        assertThat(permisos).containsEntry("deleteDelegacion", "chequeras.facturacionElectronica.eliminar");
        assertThat(permisos).containsEntry("enviarRecibo", "chequeras.facturacionElectronica.enviar");
        assertThat(permisos).containsEntry("generarRecibosEmitidos",
                "chequeras.facturacionElectronica.recibosEmitidos");
    }
}

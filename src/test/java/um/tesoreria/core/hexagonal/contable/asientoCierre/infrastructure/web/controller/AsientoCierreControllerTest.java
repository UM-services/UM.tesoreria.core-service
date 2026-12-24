package um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreLinea;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreResultado;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.in.AsientoCierreUseCase;
import um.tesoreria.core.hexagonal.contable.asientoCierre.infrastructure.web.mapper.AsientoCierreDtoMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(AsientoCierreController.class)
@Import(AsientoCierreDtoMapper.class)
class AsientoCierreControllerTest {

    private static final OffsetDateTime FECHA =
            OffsetDateTime.of(2027, 2, 28, 0, 0, 0, 0, ZoneOffset.UTC);

    @Autowired MockMvcTester mockMvc;
    @MockitoBean AsientoCierreUseCase service;

    private AsientoCierreResultado resultado(VarianteCierre variante) {
        return new AsientoCierreResultado(FECHA, null, variante.vinculo(),
                new BigDecimal("100.00"), new BigDecimal("100.00"), true,
                List.of(new AsientoCierreLinea(new BigDecimal("10102040001"), "Banco",
                        (byte) 0, new BigDecimal("100.00"))));
    }

    @Test
    void previewResultadoDevuelveElContratoJson() {
        when(service.preview(15, VarianteCierre.RESULTADO)).thenReturn(resultado(VarianteCierre.RESULTADO));

        var respuesta = mockMvc.get().uri("/api/tesoreria/core/asientoCierre/15/resultado/preview")
                .assertThat().hasStatusOk();

        respuesta.bodyJson().extractingPath("$.vinculo").isEqualTo("Asiento Cierre Resultado");
        respuesta.bodyJson().extractingPath("$.lineas[0].nombreCuenta").isEqualTo("Banco");
        verify(service).preview(15, VarianteCierre.RESULTADO);
    }

    @Test
    void registrarResultadoMapeaRequest() {
        when(service.registrar(eq(15), eq(VarianteCierre.RESULTADO), eq("Cierre"), any()))
                .thenReturn(resultado(VarianteCierre.RESULTADO));

        mockMvc.post().uri("/api/tesoreria/core/asientoCierre/15/resultado")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"concepto":"Cierre","lineas":[
                          {"numeroCuenta":10102040001,"debita":0,"importe":100.00}
                        ]}
                        """)
                .assertThat().hasStatusOk();

        verify(service).registrar(eq(15), eq(VarianteCierre.RESULTADO), eq("Cierre"), any());
    }

    @Test
    void previewActivoPasivoUsaLaVariante() {
        when(service.preview(15, VarianteCierre.ACTIVO_PASIVO))
                .thenReturn(resultado(VarianteCierre.ACTIVO_PASIVO));

        var respuesta = mockMvc.get().uri("/api/tesoreria/core/asientoCierre/15/activo-pasivo/preview")
                .assertThat().hasStatusOk();

        respuesta.bodyJson().extractingPath("$.vinculo").isEqualTo("Asiento Cierre Activo-Pasivo");
        verify(service).preview(15, VarianteCierre.ACTIVO_PASIVO);
    }
}

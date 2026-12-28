package um.tesoreria.core.hexagonal.sheet.infrastructure.web.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import um.tesoreria.core.hexagonal.sheet.domain.ports.in.SheetUseCase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(SheetController.class)
class SheetControllerTest {

    @Autowired
    private MockMvcTester mockMvc;

    @MockitoBean
    private SheetUseCase service;

    @TempDir
    Path tempDir;

    private String file;

    @BeforeEach
    void setUp() throws Exception {
        file = tempDir.resolve("reporte.xlsx").toString();
        Files.writeString(Path.of(file), "xlsx");
    }

    @Test
    void generateIngresosDevuelveElArchivoPorRutaCortaYLarga() throws Exception {
        when(service.generateIngresos(2026, 12)).thenReturn(file);
        var response = mockMvc.get().uri("/sheet/generateingresos/2026/12").exchange();
        assertThat(response).hasStatusOk();
        assertThat(response.getResponse().getHeader("Content-Disposition"))
                .isEqualTo("attachment; filename=ingresos.xlsx");
        assertThat(response.getResponse().getContentAsByteArray()).isEqualTo("xlsx".getBytes());
        assertThat(mockMvc.get().uri("/api/tesoreria/core/sheet/generateingresos/2026/12"))
                .hasStatusOk();
        verify(service, org.mockito.Mockito.times(2)).generateIngresos(2026, 12);
    }

    @Test
    void generateDeudaAceptaBodyDeTiposDeChequera() throws Exception {
        when(service.generateDeuda(eq(1), eq(37), eq(true), eq(List.of(2, 3)))).thenReturn(file);
        var response = mockMvc.post().uri("/sheet/generatedeuda/1/37/true")
                .contentType(MediaType.APPLICATION_JSON).content("[2,3]").exchange();
        assertThat(response).hasStatusOk();
        assertThat(response.getResponse().getHeader("Content-Disposition"))
                .isEqualTo("attachment; filename=deuda.xlsx");
    }

    @Test
    void generateLibroIvaYFacturasPendientesMantienenRutas() throws Exception {
        when(service.generateLibroIva(any(), any())).thenReturn(file);
        when(service.generateFacturasPendientes(any(), any())).thenReturn(file);
        assertThat(mockMvc.get().uri("/sheet/generateLibroIva/2026-12-01T00:00:00Z/2026-12-15T00:00:00Z"))
                .hasStatusOk();
        assertThat(mockMvc.get().uri("/api/tesoreria/core/sheet/generateFacturasPendientes/2026-12-01T00:00:00Z/2026-12-15T00:00:00Z"))
                .hasStatusOk();
    }
}

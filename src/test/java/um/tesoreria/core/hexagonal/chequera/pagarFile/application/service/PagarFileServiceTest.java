package um.tesoreria.core.hexagonal.chequera.pagarFile.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.env.MockEnvironment;

import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.model.PagarFileDeuda;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.out.PagarFileDeudaGateway;

class PagarFileServiceTest {

    @Test
    void generaElZipConLosRegistrosDeLaDeuda(@TempDir Path tempDir) throws Exception {
        PagarFileDeudaGateway gateway = mock(PagarFileDeudaGateway.class);
        OffsetDateTime desde = OffsetDateTime.of(2026, 4, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime hasta = OffsetDateTime.of(2026, 4, 30, 0, 0, 0, 0, ZoneOffset.UTC);
        PagarFileDeuda deuda = new PagarFileDeuda(1, 2, 3, 4, 5, 6L, desde.plusDays(10), new BigDecimal("10.00"),
                desde.plusDays(20), new BigDecimal("12.00"), desde.plusDays(30), new BigDecimal("14.00"));
        when(gateway.countByRango(desde, hasta)).thenReturn(1);
        when(gateway.findByRango(desde, hasta, 0, 5000)).thenReturn(List.of(deuda));
        MockEnvironment environment = new MockEnvironment().withProperty("path.files", tempDir.toString() + "/");
        PagarFileService service = new PagarFileService(gateway, environment);

        String output = service.generateFiles(desde, hasta);

        assertThat(output).isEqualTo(tempDir + "/PAGAR.zip");
        assertThat(Files.size(Path.of(output))).isPositive();
        try (ZipFile zip = new ZipFile(output)) {
            assertThat(zip.size()).isEqualTo(2);
            assertThat(zip.getEntry("PFXG0" + "4" + String.format("%02d", OffsetDateTime.now().getDayOfMonth())))
                    .isNotNull();
        }
    }

}

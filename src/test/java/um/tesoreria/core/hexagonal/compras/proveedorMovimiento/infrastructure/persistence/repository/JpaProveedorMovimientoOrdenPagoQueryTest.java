package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {"spring.jpa.show-sql=false", "logging.level.org.hibernate.SQL=OFF"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaProveedorMovimientoOrdenPagoQueryTest.TestAuditingConfig.class)
class JpaProveedorMovimientoOrdenPagoQueryTest {

    @TestConfiguration
    @EnableJpaAuditing
    static class TestAuditingConfig {
    }

    @Autowired
    private JpaProveedorMovimientoRepository repository;

    private Long id101;
    private Long id102;
    private Long id103;

    @BeforeEach
    void setUp() {
        id101 = save(6, 10L, 3, "Luz del Sur SA", "Pago de luz",
                LocalDate.of(2025, 3, 4), null, 1).getProveedorMovimientoId();
        id102 = save(6, 11L, null, "Personal", "Sueldos marzo",
                LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 11), 2).getProveedorMovimientoId();
        id103 = save(1, 13L, 3, "Luz del Sur SA", "Factura",
                LocalDate.of(2025, 3, 12), null, 1).getProveedorMovimientoId();
        save(6, 1L, 3, "Luz del Sur SA", "Ejercicio anterior",
                LocalDate.of(2024, 12, 30), null, 1);
    }

    private ProveedorMovimientoEntity save(Integer comprobanteId, Long numero, Integer proveedorId,
                                           String beneficiario, String concepto, LocalDate fecha,
                                           LocalDate anulada, Integer geograficaId) {
        return repository.saveAndFlush(ProveedorMovimientoEntity.builder()
                .comprobanteId(comprobanteId)
                .prefijo(2025)
                .numeroComprobante(numero)
                .proveedorId(proveedorId)
                .nombreBeneficiario(beneficiario)
                .concepto(concepto)
                .fechaComprobante((anulada == null ? fecha : fecha).atStartOfDay().atOffset(ZoneOffset.UTC))
                .importe(new BigDecimal("1500.00"))
                .fechaAnulacion(anulada == null ? null : anulada.atStartOfDay().atOffset(ZoneOffset.UTC))
                .geograficaId(geograficaId)
                .build());
    }

    private static OffsetDateTime inicio(LocalDate fecha) {
        return fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }

    private List<Long> ids(OffsetDateTime desde, OffsetDateTime hastaExclusivo,
                           Integer geograficaId, Integer proveedorId) {
        return repository.findOrdenPagoIds(
                inicio(LocalDate.of(2025, 1, 1)), inicio(LocalDate.of(2025, 12, 31)),
                desde, hastaExclusivo, geograficaId, proveedorId);
    }

    @Test
    void filtraComprobanteSeisDentroDelEjercicio() {
        assertThat(ids(null, null, null, null)).containsExactlyInAnyOrder(id102, id101);
        assertThat(repository.findOrdenPagoIds(null, null, null, null, null, null)).isEmpty();
    }

    @Test
    void aplicaSedeProveedorYFechasConLimiteSuperiorExclusivo() {
        assertThat(ids(null, null, 2, null)).containsExactly(id102);
        assertThat(ids(null, null, null, 3)).containsExactly(id101);
        assertThat(ids(inicio(LocalDate.of(2025, 3, 5)), null, null, null)).containsExactly(id102);
        assertThat(ids(null, inicio(LocalDate.of(2025, 3, 10)), null, null)).containsExactly(id101);
        assertThat(ids(null, inicio(LocalDate.of(2025, 3, 11)), null, null))
                .containsExactlyInAnyOrder(id102, id101);
    }

    @Test
    void traeLasCabecerasPedidasPorNumeroDescendenteYSoloOrdenesDePago() {
        List<ProveedorMovimientoOrdenPago> resultado = repository.findOrdenesPago(
                List.of(id101, id102, id103), null, List.of());

        assertThat(resultado).extracting(ProveedorMovimientoOrdenPago::proveedorMovimientoId)
                .containsExactly(id102, id101);
        assertThat(resultado.getFirst().proveedorId()).isNull();
        assertThat(resultado.getFirst().fechaAnulacion()).isNotNull();
        assertThat(resultado.getLast().proveedorId()).isEqualTo(3);
    }

    @Test
    void conTextoBuscaEnBeneficiarioYConceptoYSumaLasQueCoincidenPorTitular() {
        List<Long> pedidas = List.of(id101, id102);

        assertThat(conTexto(pedidas, "del Sur", List.of())).containsExactly(id101);
        assertThat(conTexto(pedidas, "marzo", null)).containsExactly(id102);
        assertThat(conTexto(pedidas, "del Sur", List.of(id102))).containsExactly(id102, id101);
        assertThat(conTexto(pedidas, "otro", List.of())).isEmpty();
    }

    @Test
    void losComodinesDelTextoSeBuscanLiterales() {
        Long conComodines = save(6, 20L, 3, "100% A_B!", "Ajuste",
                LocalDate.of(2025, 4, 1), null, 1).getProveedorMovimientoId();
        List<Long> pedidas = List.of(id101, id102, conComodines);

        assertThat(conTexto(pedidas, "%", List.of())).containsExactly(conComodines);
        assertThat(conTexto(pedidas, "_", List.of())).containsExactly(conComodines);
        assertThat(conTexto(pedidas, "B!", List.of())).containsExactly(conComodines);
    }

    private List<Long> conTexto(List<Long> pedidas, String texto, List<Long> idsPorTitular) {
        return repository.findOrdenesPago(pedidas, texto, idsPorTitular).stream()
                .map(ProveedorMovimientoOrdenPago::proveedorMovimientoId)
                .toList();
    }
}

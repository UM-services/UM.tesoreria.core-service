package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.jdbc.core.JdbcTemplate;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaOrdenPagoConsultaRepositoryAdapter.class, JpaOrdenPagoConsultaRepositoryAdapterTest.TestAuditingConfig.class})
class JpaOrdenPagoConsultaRepositoryAdapterTest {

    @EnableJpaAuditing
    static class TestAuditingConfig {}

    @Autowired
    private JpaOrdenPagoConsultaRepositoryAdapter adapter;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc.update("INSERT INTO ejercicios (eje_id, eje_nombre, eje_fechainicio, eje_fechafin, eje_bloqueado, created)"
                + " VALUES (2025, '2025', TIMESTAMP '2025-01-01 00:00:00', TIMESTAMP '2025-12-31 00:00:00', 0, CURRENT_TIMESTAMP)");
        jdbc.update("INSERT INTO proveedores (prv_id, prv_razon, created) VALUES (3, 'Luz del Sur SA', CURRENT_TIMESTAMP)");

        ordenPago(101L, 6, 10L, 3, "Luz del Sur SA", "Pago de luz", "2025-03-04", null, 1);
        valor(1001L, 101L, 555L, "Luz del Sur SA");
        ordenPago(102L, 6, 11L, null, "Personal", "Sueldos marzo", "2025-03-10", "2025-03-11", 2);
        valor(1002L, 102L, 556L, "Banco Nación");
        ordenPago(103L, 6, 12L, 3, "Luz del Sur SA", "Sin valores", "2025-03-12", null, 1);
        ordenPago(104L, 1, 13L, 3, "Luz del Sur SA", "Factura", "2025-03-12", null, 1);
        valor(1004L, 104L, 557L, "Factura");
        ordenPago(105L, 6, 1L, 3, "Luz del Sur SA", "Ejercicio anterior", "2024-12-30", null, 1);
        valor(1005L, 105L, 558L, "Luz del Sur SA");
    }

    private void ordenPago(Long id, Integer comprobante, Long numero, Integer proveedor, String beneficiario,
                           String concepto, String fecha, String anulado, Integer geografica) {
        jdbc.update("INSERT INTO movprov (mvp_id, mvp_tco_id, mvp_prefijo, mvp_nrocomprob, mvp_prv_id,"
                        + " mvp_nombrebeneficiario, mvp_concepto, mvp_fechacomprob, mvp_importe, mvp_anulado,"
                        + " mvp_fechareg, mvp_nrocomp, geografica_id, created)"
                        + " VALUES (?, ?, 2025, ?, ?, ?, ?, CAST(? AS TIMESTAMP), 1500.00, CAST(? AS TIMESTAMP),"
                        + " TIMESTAMP '2025-03-04 00:00:00', 77, ?, CURRENT_TIMESTAMP)",
                id, comprobante, numero, proveedor, beneficiario, concepto, fecha + " 00:00:00",
                anulado == null ? null : anulado + " 00:00:00", geografica);
    }

    private void valor(Long valorId, Long ordenPagoId, Long numero, String titular) {
        jdbc.update("INSERT INTO valores (val_id, val_numero, val_importe, val_nombretitular, created)"
                + " VALUES (?, ?, 1500.00, ?, CURRENT_TIMESTAMP)", valorId, numero, titular);
        jdbc.update("INSERT INTO movprov_detallevalores (opv_id, opv_orp_id, opv_orden, opv_val_id, created)"
                + " VALUES (?, ?, 1, ?, CURRENT_TIMESTAMP)", valorId, ordenPagoId, valorId);
    }

    private List<Long> ids(OrdenPagoFiltro filtro) {
        return adapter.search(filtro).stream().map(OrdenPagoResumen::proveedorMovimientoId).toList();
    }

    @Test
    void listaSoloOrdenesDePagoDelEjercicioConValoresPorNumeroDescendente() {
        List<OrdenPagoResumen> resultado = adapter.search(new OrdenPagoFiltro(2025, null, null, null, null, null, null));

        assertThat(resultado).extracting(OrdenPagoResumen::proveedorMovimientoId).containsExactly(102L, 101L);
        OrdenPagoResumen luz = resultado.get(1);
        assertThat(luz.proveedor()).isEqualTo("Luz del Sur SA");
        assertThat(luz.anulada()).isFalse();
        assertThat(resultado.get(0).anulada()).isTrue();
        assertThat(resultado.get(0).proveedor()).isNull();
    }

    @Test
    void filtraPorSedeProveedorYFechas() {
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, null, null, 2))).containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, 3, null, null, null, null, null))).containsExactly(101L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 5), null, null, null, null)))
                .containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, LocalDate.of(2025, 3, 4), null, null, null)))
                .containsExactly(101L);
    }

    @Test
    void elLimiteSuperiorIncluyeElDiaCompletoYNoDesborda() {
        assertThat(ids(new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 10), null, null, null)))
                .containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 5), LocalDate.MAX, null, null, null)))
                .containsExactly(102L);
    }

    @Test
    void elLimiteSuperiorNoIncluyeLaMedianocheDelDiaSiguiente() {
        ordenPago(106L, 6, 14L, 3, "Luz del Sur SA", "Primera hora", "2025-03-11", null, 1);
        valor(1006L, 106L, 559L, "Luz del Sur SA");

        assertThat(ids(new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 10), null, null, null)))
                .containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, LocalDate.of(2025, 3, 10), LocalDate.of(2025, 3, 11), null, null, null)))
                .containsExactly(106L, 102L);
    }

    @Test
    void filtraPorNumeroYTitularDelValorConceptoOBeneficiario() {
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, 556L, null, null))).containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, null, "Nación", null))).containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, null, "Sueldos", null))).containsExactly(102L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, null, "Luz", null))).containsExactly(101L);
        assertThat(ids(new OrdenPagoFiltro(2025, null, null, null, null, "100%", null))).isEmpty();
    }

    @Test
    void editarSoloCambiaBeneficiarioYConcepto() {
        Map<String, Object> antes = jdbc.queryForMap("SELECT mvp_importe, mvp_fechareg, mvp_nrocomp, mvp_anulado,"
                + " mvp_nrocomprob FROM movprov WHERE mvp_id = 102");

        OrdenPagoResumen resultado = adapter.updateDatos(102L, new OrdenPagoDatos("Personal UM", "Sueldos marzo 2025"));

        assertThat(resultado.nombreBeneficiario()).isEqualTo("Personal UM");
        assertThat(resultado.concepto()).isEqualTo("Sueldos marzo 2025");
        Map<String, Object> despues = jdbc.queryForMap("SELECT mvp_importe, mvp_fechareg, mvp_nrocomp, mvp_anulado,"
                + " mvp_nrocomprob, mvp_nombrebeneficiario, mvp_concepto FROM movprov WHERE mvp_id = 102");
        assertThat(despues.get("MVP_NOMBREBENEFICIARIO")).isEqualTo("Personal UM");
        assertThat(despues.get("MVP_CONCEPTO")).isEqualTo("Sueldos marzo 2025");
        assertThat(despues.get("MVP_IMPORTE")).isEqualTo(antes.get("MVP_IMPORTE"));
        assertThat(despues.get("MVP_FECHAREG")).isEqualTo(antes.get("MVP_FECHAREG"));
        assertThat(despues.get("MVP_NROCOMP")).isEqualTo(antes.get("MVP_NROCOMP"));
        assertThat(despues.get("MVP_ANULADO")).isEqualTo(antes.get("MVP_ANULADO"));
        assertThat(despues.get("MVP_NROCOMPROB")).isEqualTo(antes.get("MVP_NROCOMPROB"));
        assertThat((BigDecimal) despues.get("MVP_IMPORTE")).isEqualByComparingTo("1500.00");
    }

    @Test
    void findOrdenPagoIgnoraOtrosComprobantes() {
        assertThat(adapter.findOrdenPago(101L)).isPresent();
        assertThat(adapter.findOrdenPago(104L)).isEmpty();
        assertThat(adapter.findOrdenPago(999L)).isEmpty();
    }
}

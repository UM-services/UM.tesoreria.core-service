package um.tesoreria.core.hexagonal.pagos.ordenPago;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoConsultaRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Búsqueda por texto del listado de órdenes de pago contra MySQL: las columnas son
 * {@code latin1_swedish_ci}, que ignora tildes y mayúsculas, y H2 no reproduce esa collation.
 */
@SpringBootTest
@ActiveProfiles("it")
@Transactional(readOnly = true)
class OrdenPagoConsultaIT {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private OrdenPagoConsultaRepository repository;

    @Test
    void elTextoIgnoraTildesYMayusculas() {
        Integer ejercicioId = jdbc.queryForList("""
                        SELECT e.eje_id
                          FROM ejercicios e
                          JOIN movprov m ON m.mvp_tco_id = 6
                           AND m.mvp_fechacomprob BETWEEN e.eje_fechainicio AND e.eje_fechafin
                          JOIN movprov_detallevalores dv ON dv.opv_orp_id = m.mvp_id
                          JOIN valores v ON v.val_id = dv.opv_val_id
                         WHERE v.val_nombretitular LIKE CONVERT('%ción%' USING latin1) COLLATE latin1_bin
                         ORDER BY e.eje_id DESC LIMIT 1
                        """, Integer.class)
                .stream().findFirst().orElse(null);
        assumeTrue(ejercicioId != null, "La base de este entorno no tiene titulares con tilde");

        List<Long> conTilde = buscar(ejercicioId, "ción");

        assertThat(conTilde).isNotEmpty();
        assertThat(buscar(ejercicioId, "cion")).isEqualTo(conTilde);
        assertThat(buscar(ejercicioId, "CION")).isEqualTo(conTilde);
    }

    private List<Long> buscar(Integer ejercicioId, String texto) {
        return repository.search(new OrdenPagoFiltro(ejercicioId, null, null, null, null, texto, null)).stream()
                .map(OrdenPagoResumen::proveedorMovimientoId)
                .toList();
    }
}

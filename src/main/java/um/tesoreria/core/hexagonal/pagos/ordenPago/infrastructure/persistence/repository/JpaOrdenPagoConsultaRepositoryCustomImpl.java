package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.OffsetDateTime;
import java.util.List;

public class JpaOrdenPagoConsultaRepositoryCustomImpl implements JpaOrdenPagoConsultaRepositoryCustom {

    private final NamedParameterJdbcTemplate jdbc;

    public JpaOrdenPagoConsultaRepositoryCustomImpl(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Ids del listado de `frmListadoOrdenesPago` (`clsDAOMovProv.collectionFilter`): comprobante 6
     * con fecha dentro del ejercicio y al menos un valor, ordenados por número descendente. El
     * número y el titular del valor se buscan en los valores de la propia orden.
     */
    @Override
    public List<Long> searchIds(Integer ejercicioId,
                                Integer geograficaId,
                                Integer proveedorId,
                                OffsetDateTime desde,
                                OffsetDateTime hastaExclusivo,
                                Long numeroValor,
                                String texto) {
        StringBuilder sql = new StringBuilder("""
                SELECT m.mvp_id
                FROM movprov m
                JOIN ejercicios e ON e.eje_id = :ejercicioId
                 AND m.mvp_fechacomprob BETWEEN e.eje_fechainicio AND e.eje_fechafin
                WHERE m.mvp_tco_id = 6
                """);
        if (geograficaId != null) {
            sql.append(" AND m.geografica_id = :geograficaId\n");
        }
        if (proveedorId != null) {
            sql.append(" AND m.mvp_prv_id = :proveedorId\n");
        }
        if (desde != null) {
            sql.append(" AND m.mvp_fechacomprob >= :desde\n");
        }
        if (hastaExclusivo != null) {
            sql.append(" AND m.mvp_fechacomprob < :hastaExclusivo\n");
        }
        sql.append("""
                 AND EXISTS (
                     SELECT 1
                     FROM movprov_detallevalores dv
                     JOIN valores v ON v.val_id = dv.opv_val_id
                     WHERE dv.opv_orp_id = m.mvp_id
                """);
        if (numeroValor != null) {
            sql.append("       AND v.val_numero = :numeroValor\n");
        }
        if (texto != null) {
            sql.append("""
                           AND (v.val_nombretitular LIKE :texto
                                OR m.mvp_concepto LIKE :texto
                                OR m.mvp_nombrebeneficiario LIKE :texto)
                    """);
        }
        sql.append(") ORDER BY m.mvp_nrocomprob DESC, m.mvp_id DESC");

        MapSqlParameterSource params = new MapSqlParameterSource("ejercicioId", ejercicioId);
        if (geograficaId != null) {
            params.addValue("geograficaId", geograficaId);
        }
        if (proveedorId != null) {
            params.addValue("proveedorId", proveedorId);
        }
        if (desde != null) {
            params.addValue("desde", desde);
        }
        if (hastaExclusivo != null) {
            params.addValue("hastaExclusivo", hastaExclusivo);
        }
        if (numeroValor != null) {
            params.addValue("numeroValor", numeroValor);
        }
        if (texto != null) {
            params.addValue("texto", texto);
        }
        return jdbc.queryForList(sql.toString(), params, Long.class);
    }
}

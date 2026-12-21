package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.persistence.entity.OrdenPagoConsultaEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface JpaOrdenPagoConsultaRepository extends JpaRepository<OrdenPagoConsultaEntity, Long> {

    /**
     * Ids del listado de `frmListadoOrdenesPago` (`clsDAOMovProv.collectionFilter`): comprobante 6
     * con fecha dentro del ejercicio y al menos un valor, ordenados por número descendente. El
     * número y el titular del valor se buscan en los valores de la propia orden.
     */
    @Query(value = """
            SELECT m.mvp_id
            FROM movprov m
            JOIN ejercicios e ON e.eje_id = :ejercicioId
             AND m.mvp_fechacomprob BETWEEN e.eje_fechainicio AND e.eje_fechafin
            WHERE m.mvp_tco_id = 6
              AND (:geograficaId IS NULL OR m.geografica_id = :geograficaId)
              AND (:proveedorId IS NULL OR m.mvp_prv_id = :proveedorId)
              AND (:desde IS NULL OR m.mvp_fechacomprob >= :desde)
              AND (:hastaExclusivo IS NULL OR m.mvp_fechacomprob < :hastaExclusivo)
              AND EXISTS (
                  SELECT 1
                  FROM movprov_detallevalores dv
                  JOIN valores v ON v.val_id = dv.opv_val_id
                  WHERE dv.opv_orp_id = m.mvp_id
                    AND (:numeroValor IS NULL OR v.val_numero = :numeroValor)
                    AND (:texto IS NULL
                         OR v.val_nombretitular LIKE :texto
                         OR m.mvp_concepto LIKE :texto
                         OR m.mvp_nombrebeneficiario LIKE :texto))
            ORDER BY m.mvp_nrocomprob DESC, m.mvp_id DESC
            """, nativeQuery = true)
    List<Long> searchIds(@Param("ejercicioId") Integer ejercicioId,
                         @Param("geograficaId") Integer geograficaId,
                         @Param("proveedorId") Integer proveedorId,
                         @Param("desde") OffsetDateTime desde,
                         @Param("hastaExclusivo") OffsetDateTime hastaExclusivo,
                         @Param("numeroValor") Long numeroValor,
                         @Param("texto") String texto);

    Optional<OrdenPagoConsultaEntity> findByProveedorMovimientoIdAndComprobanteId(Long proveedorMovimientoId,
                                                                                Integer comprobanteId);
}

package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model;

import java.time.LocalDateTime;

public record ProveedorValor(
        Long proveedorValorId,
        Long proveedorMovimientoId,
        Integer orden,
        Long valorMovimientoId,
        LocalDateTime created,
        LocalDateTime updated
) {

    public ProveedorValor(Long proveedorValorId, Long proveedorMovimientoId, Integer orden, Long valorMovimientoId) {
        this(proveedorValorId, proveedorMovimientoId, orden, valorMovimientoId, null, null);
    }
}

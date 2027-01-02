package um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;

import java.util.List;
import java.util.Optional;

public interface ProveedorValorRepository {

    List<ProveedorValor> findAllByProveedorMovimientoId(Long proveedorMovimientoId);

    List<ProveedorValorReferencia> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds);

    List<ProveedorValor> findAllByValorMovimientoId(Long valorMovimientoId);

    Optional<ProveedorValor> findFirstByValorMovimientoId(Long valorMovimientoId);

    Optional<ProveedorValor> findFirstByProveedorMovimientoIdOrderByOrdenDesc(Long proveedorMovimientoId);

    Optional<ProveedorValor> findByProveedorValorId(Long proveedorValorId);

    List<ProveedorValor> findAllByIdIn(List<Long> proveedorValorIds);

    ProveedorValor save(ProveedorValor proveedorValor);

    void deleteByProveedorValorId(Long proveedorValorId);

    void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds);
}

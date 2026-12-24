package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.Entrega;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EntregaRepository {
    Optional<Entrega> findById(Long entregaId);

    Optional<Entrega> findByEntregaId(Long entregaId);

    List<Entrega> findAllByEntregaIdIn(List<Long> entregaIds);

    List<Entrega> findAllByEntregaIdInOrderByFechaContableAscOrdenContableAsc(List<Long> entregaIds);

    List<Entrega> findAllByEntregaIdInAndAnuladaOrderByFechaContableAscOrdenContableAsc(
            List<Long> entregaIds, Byte anulada);

    Entrega save(Entrega entrega);

    void deleteByEntregaId(Long entregaId);

    Optional<Integer> findMaxOrdenContableByFecha(OffsetDateTime fechaContable);

}
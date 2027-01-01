package um.tesoreria.core.hexagonal.compras.correlativo.domain.ports.in;

import java.util.Optional;

/**
 * Reserva atómica del correlativo anual de compras, compartida por los slices de
 * {@code compras/pedidos} sin exponer sus entidades ni repositorios.
 */
public interface ReservarCorrelativoAnualUseCase {

    int reservar(Integer ejercicioId, Integer anio, Operaciones operaciones);

    interface Operaciones {

        boolean exists(Integer ejercicioId);

        void crear(Integer ejercicioId, Integer anio);

        Optional<Integer> incrementarConLock(Integer ejercicioId);

    }

}

package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import java.util.List;

public interface SearchValorMovimientoIdsUseCase {

    /** De los valores pedidos, los que existen y cumplen los filtros informados. */
    List<Long> searchIds(Request request);

    /** {@code numero} es exacto; {@code nombreTitular} se busca contenido. Nulos no filtran. */
    record Request(List<Long> valorMovimientoIds, Long numero, String nombreTitular) {
    }
}

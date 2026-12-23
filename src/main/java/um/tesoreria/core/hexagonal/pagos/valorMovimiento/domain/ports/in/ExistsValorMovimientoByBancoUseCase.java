package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

public interface ExistsValorMovimientoByBancoUseCase {

    boolean existsByBanco(Integer valorId, Long numero, Long bancariaIdOrigen);
}

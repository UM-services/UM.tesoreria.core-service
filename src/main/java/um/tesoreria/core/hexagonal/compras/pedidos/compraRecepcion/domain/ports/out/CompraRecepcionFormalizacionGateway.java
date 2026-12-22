package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.model.CompraFormalizacionDatos;

import java.util.List;
import java.util.Optional;

public interface CompraRecepcionFormalizacionGateway {

    List<CompraFormalizacionDatos> listarPorEjercicio(Integer ejercicioId);

    Optional<CompraFormalizacionDatos> findById(Long compraFormalizacionId);

}

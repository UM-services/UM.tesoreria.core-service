package um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;

import java.util.List;

public interface FindAllProductoTipoChequeraByTipoChequeraUseCase {

    List<ProductoTipoChequera> findAllByTipoChequera(Integer facultadId, Integer lectivoId, Integer tipochequeraId);

}

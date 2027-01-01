package um.tesoreria.core.hexagonal.chequera.producto.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;

import java.util.List;

public interface ProductoTipoChequeraRepository {

    List<ProductoTipoChequera> findAllByFacultadIdAndLectivoIdAndTipochequeraId(
            Integer facultadId, Integer lectivoId, Integer tipochequeraId);

}

package um.tesoreria.core.hexagonal.chequera.producto.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.producto.application.exception.ProductoException;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.Producto;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.FindAllProductoTipoChequeraByTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetAllProductosUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final GetAllProductosUseCase getAllProductosUseCase;
    private final GetProductoByIdUseCase getProductoByIdUseCase;
    private final FindAllProductoTipoChequeraByTipoChequeraUseCase findAllProductoTipoChequeraByTipoChequeraUseCase;

    public List<Producto> findAll() {
        return getAllProductosUseCase.getAllProductos();
    }

    public List<ProductoTipoChequera> findAllByTipoChequera(Integer facultadId, Integer lectivoId,
                                                            Integer tipochequeraId) {
        return findAllProductoTipoChequeraByTipoChequeraUseCase.findAllByTipoChequera(
                facultadId, lectivoId, tipochequeraId);
    }

    public Producto findByProductoId(Integer productoId) {
        return getProductoByIdUseCase.getProductoById(productoId)
                .orElseThrow(() -> new ProductoException(productoId));
    }

}

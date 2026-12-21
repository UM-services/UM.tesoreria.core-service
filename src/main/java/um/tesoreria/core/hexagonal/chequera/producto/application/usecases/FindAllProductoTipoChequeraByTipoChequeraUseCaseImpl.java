package um.tesoreria.core.hexagonal.chequera.producto.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.FindAllProductoTipoChequeraByTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.out.ProductoTipoChequeraRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindAllProductoTipoChequeraByTipoChequeraUseCaseImpl
        implements FindAllProductoTipoChequeraByTipoChequeraUseCase {

    private final ProductoTipoChequeraRepository repository;

    @Override
    public List<ProductoTipoChequera> findAllByTipoChequera(Integer facultadId, Integer lectivoId,
                                                           Integer tipochequeraId) {
        return repository.findAllByFacultadIdAndLectivoIdAndTipochequeraId(
                facultadId, lectivoId, tipochequeraId);
    }

}

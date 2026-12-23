package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.ValorMovimientoRequest;

@Component
public class CompraDtoMapper {

    public CompraGateway.ValorMovimientoData toData(ValorMovimientoRequest request) {
        if (request == null) {
            return null;
        }
        return new CompraGateway.ValorMovimientoData(
                request.getValorMovimientoId(), request.getValorId(), request.getFechaEmision(),
                request.getNumero(), request.getBancariaIdOrigen(), request.getFechaEfectivizacion(),
                request.getImporte(), request.getEstado(), request.getNombreTitular(),
                request.getCuitTitular(), request.getReemplazo(), request.getFechaContable(),
                request.getOrdenContable(), request.getLetras(), request.getFechaContableAnulacion(),
                request.getOrdenContableAnulacion());
    }
}

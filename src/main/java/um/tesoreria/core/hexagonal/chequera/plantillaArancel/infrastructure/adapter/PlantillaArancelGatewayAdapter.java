package um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.ports.in.FindByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoCuota.domain.ports.in.GetLectivoCuotasByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaCuotaSource;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.out.PlantillaArancelGateway;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PlantillaArancelGatewayAdapter implements PlantillaArancelGateway {

    private final GetLectivoCuotasByFacultadLectivoTipoUseCase getLectivoCuotasUseCase;
    private final FindByUniqueUseCase findByUniqueUseCase;

    @Override
    public List<PlantillaCuotaSource> findCuotas(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return getLectivoCuotasUseCase.getLectivoCuotasByFacultadLectivoTipo(facultadId, lectivoId, tipoChequeraId)
                .stream()
                .map(cuota -> new PlantillaCuotaSource(cuota.getProductoId(), cuota.getAlternativaId(),
                        cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(), cuota.getVencimiento1(),
                        cuota.getImporte1(), cuota.getVencimiento2(), cuota.getImporte2(),
                        cuota.getVencimiento3(), cuota.getImporte3()))
                .toList();
    }

    @Override
    public BigDecimal findPorcentaje(Integer arancelTipoId, Integer productoId) {
        try {
            return findByUniqueUseCase.findByUnique(arancelTipoId, productoId).getPorcentaje();
        } catch (RuntimeException e) {
            return BigDecimal.ZERO;
        }
    }
}

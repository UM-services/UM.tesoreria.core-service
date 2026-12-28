package um.tesoreria.core.hexagonal.chequera.plantillaArancel.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaArancel;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaCuotaSource;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.in.PlantillaArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.ports.out.PlantillaArancelGateway;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlantillaArancelService implements PlantillaArancelUseCase {

    private static final BigDecimal CIEN = new BigDecimal(100);

    private final PlantillaArancelGateway gateway;

    @Override
    public List<PlantillaArancel> findAllByPlantilla(Integer facultadId, Integer lectivoId,
                                                     Integer tipoChequeraId, Integer arancelTipoId) {
        List<PlantillaArancel> cuotas = new ArrayList<>();
        for (PlantillaCuotaSource modelo : gateway.findCuotas(facultadId, lectivoId, tipoChequeraId)) {
            BigDecimal porcentaje = gateway.findPorcentaje(arancelTipoId, modelo.productoId());
            if (porcentaje == null) porcentaje = BigDecimal.ZERO;
            BigDecimal importe1 = modelo.importe1().multiply(porcentaje).divide(CIEN);
            BigDecimal importe2 = modelo.importe2().multiply(porcentaje).divide(CIEN);
            BigDecimal importe3 = modelo.importe3().multiply(porcentaje).divide(CIEN);
            cuotas.add(PlantillaArancel.builder()
                    .facultadId(facultadId).lectivoId(lectivoId).tipochequeraId(tipoChequeraId)
                    .aranceltipoId(arancelTipoId).productoId(modelo.productoId())
                    .alternativaId(modelo.alternativaId()).cuotaId(modelo.cuotaId())
                    .mes(modelo.mes()).anho(modelo.anho()).porcentaje(porcentaje)
                    .vencimiento1(modelo.vencimiento1()).importe1(importe1)
                    .importe1original(modelo.importe1())
                    .vencimiento2(modelo.vencimiento2()).importe2(importe2)
                    .importe2original(modelo.importe2())
                    .vencimiento3(modelo.vencimiento3()).importe3(importe3)
                    .importe3original(modelo.importe3()).build());
        }
        return cuotas;
    }
}

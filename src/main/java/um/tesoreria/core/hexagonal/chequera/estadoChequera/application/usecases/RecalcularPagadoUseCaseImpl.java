package um.tesoreria.core.hexagonal.chequera.estadoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.model.RecalcularPagoEstado;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.in.RecalcularPagadoUseCase;
import um.tesoreria.core.hexagonal.chequera.estadoChequera.domain.ports.out.RecalcularPagadoGateway;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Paridad con {@code clsCtlChequera.recalculatePago}: por cada pago registrado se
 * vuelve a ejecutar el marcado de la cuota, que recalcula {@code pagado} y los
 * totales del producto/alternativa.
 *
 * <p>El legacy invoca el marcado una vez por pago; acá se agrupa por cuota porque
 * el resultado es idempotente y evita repetir el recálculo de totales.</p>
 */
@Component
@RequiredArgsConstructor
public class RecalcularPagadoUseCaseImpl implements RecalcularPagadoUseCase {

    private final RecalcularPagadoGateway gateway;

    @Override
    @Transactional
    public int recalcular(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        List<RecalcularPagoEstado> pagos = gateway.findPagos(facultadId, tipoChequeraId, chequeraSerieId);
        Set<String> cuotas = new LinkedHashSet<>();
        for (RecalcularPagoEstado pago : pagos) {
            String clave = pago.getProductoId() + "/" + pago.getAlternativaId() + "/" + pago.getCuotaId();
            if (!cuotas.add(clave)) {
                continue;
            }
            gateway.marcarPago(facultadId, tipoChequeraId, chequeraSerieId,
                    pago.getProductoId(), pago.getAlternativaId(), pago.getCuotaId());
        }
        return cuotas.size();
    }
}
